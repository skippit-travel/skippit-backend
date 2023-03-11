package com.tnt.skipper.service.register;

import com.tnt.skipper.dto.auth.RegisterDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.AuthProvider;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.availability.AvailabilityConfigService;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformProfile;
import com.tnt.skipper.utils.AuthUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * @author TnT
 */
@Transactional
@Service(value = RegisterService.SPRING_KEY)
public class RegisterService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.register.RegisterService";

    private final RoleService roleService;
    private final UserService userService;
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;
    private final AvailabilityConfigService availabilityConfigService;

    /**
     * Constructor
     *
     * @param roleService RoleService
     * @param userService UserService
     * @param accountService AccountService
     * @param passwordEncoder PasswordEncoder
     * @param userDetailsService UserDetailsService
     * @param availabilityConfigService AvailabilityConfigService
     */
    public RegisterService(
            RoleService roleService,
            UserService userService,
            AccountService accountService,
            PasswordEncoder passwordEncoder,
            UserDetailsService userDetailsService,
            AvailabilityConfigService availabilityConfigService
    ) {
        this.roleService = roleService;
        this.userService = userService;
        this.accountService = accountService;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
        this.availabilityConfigService = availabilityConfigService;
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
        user.setStatus(Status.PENDING); // Make status PENDING until user confirms their account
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
    public Account createAccountForUser(Long userId) {
        // Add new role Business to user
        var user = userService.findOne(userId);
        var businessRole = roleService.findOneByCode(Role.BUSINESS);
        user.getRoles().add(businessRole);
        userService.save(user);

        // Create the new Business account for user
        Account account = TransformProfile.getNew(user);
        account = accountService.save(account);

        AvailabilityConfig config = new AvailabilityConfig();
        config.setAccount(account);
        availabilityConfigService.save(config);

        return account;
    }
}