package com.tnt.skipper.service.register;

import com.tnt.skipper.dto.auth.RegisterDto;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.AuthProvider;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.product.crew.TransformCrew;
import com.tnt.skipper.utils.AuthUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @author TnT
 */
@Transactional
@Service(value = RegisterService.SPRING_KEY)
public class RegisterService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.register.RegisterService";

    private final RoleService roleService;
    private final UserService userService;
    private final CrewService crewService;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;

    /**
     * Constructor
     *
     * @param roleService RoleService
     * @param userService UserService
     * @param crewService CrewService
     * @param passwordEncoder PasswordEncoder
     * @param userDetailsService UserDetailsService
     */
    public RegisterService(
            RoleService roleService,
            UserService userService,
            CrewService crewService,
            PasswordEncoder passwordEncoder,
            UserDetailsService userDetailsService
    ) {
        this.roleService = roleService;
        this.userService = userService;
        this.crewService = crewService;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Create User from native register flow
     * 1. Create User and UserDetails
     * 2. Add User role
     * 3. Add the user to ArangoDB
     *
     * @param dto Dto from which to create user
     * @return The newly created user
     */
    public User createNativeUser(RegisterDto dto) {
        List<Role> roles = roleService.findAllByCodes(dto.getRoles());

        // Create user details for new user
        UserDetails userDetails = new UserDetails();
        userDetails.setFirstName(dto.getFirstName());
        userDetails.setLastName(dto.getLastName());
        userDetails = userDetailsService.save(userDetails);

        // Create new user
        User user = new User();
        user.setRoles(new HashSet<>(roles));
        user.setUserDetails(userDetails);
        user.setStatus(Status.PENDING); // Make status PENDING until user confirms their email
        user.setLastLogin(ZonedDateTime.now());
        user.getCredentials().setEmail(dto.getEmail().toLowerCase());
        user.getCredentials().setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        user.setConfirmationToken(UUID.randomUUID().toString()); // Generate random 36-character string token for confirmation link
        user = userService.save(user);

        return user;
    }

    /**
     * Create native user from a Social Provider
     *
     * @param id User id
     * @param email User email
     * @param firstName User first name
     * @param lastName User last name
     * @param roles User roles
     * @param provider Social provider (eg FACEBOOK, TWITTER, GOOGLE)
     * @return The created user
     */
    public User createSocialUser(String id, String email, String firstName, String lastName, List<String> roles, AuthProvider provider) {
        Set<Role> roleSet = new HashSet<>(roleService.findAllByCodes(roles));

        // Create user details for new user
        UserDetails userDetails = new UserDetails();
        userDetails.setFirstName(firstName);
        userDetails.setLastName(lastName);
        userDetails = userDetailsService.save(userDetails);

        // Create new user
        User user = new User();
        user.setRoles(roleSet);
        user.setUserDetails(userDetails);
        user.setStatus(Status.ACTIVE);
        user.setLastLogin(ZonedDateTime.now());
        user.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
//        user.getCredentials().setEmail(AuthUtils.SOCIAL_USERNAME_SSO);
        user.getCredentials().setPassword(AuthUtils.SOCIAL_PASSWORD_SSO);
        user.getCredentials().setSocialId(id, provider);
        user.getCredentials().setSocialEmail(email.toLowerCase(), provider);
        user = userService.save(user);

        return user;
    }

    /**
     * Create Profile for user
     *
     * @param userId User to create business profile for
     * @return Newly created business profile
     */
    public Crew createCrewForUser(Long userId) {
        // Add new role Business to user
        var user = userService.findOne(userId);
        if (
            user.getRoles()
                .stream()
                .map(Role::getCode)
                .noneMatch(Role.BUSINESS::equals)
        ) {
            var businessRole = roleService.findOneByCode(Role.BUSINESS);
            user.getRoles().add(businessRole);
            user = userService.save(user);
        }

        // Create the new Business crew for user
        Crew crew = TransformCrew.getNew(user);
        return crewService.save(crew);
    }
}