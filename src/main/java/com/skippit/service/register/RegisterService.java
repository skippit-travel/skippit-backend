package com.skippit.service.register;

import com.skippit.dto.auth.RegisterDto;
import com.skippit.model.base.Status;
import com.skippit.model.role.Role;
import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.User;
import com.skippit.model.user.UserDetails;
import com.skippit.service.role.RoleService;
import com.skippit.service.user.UserDetailsService;
import com.skippit.service.user.UserService;
import com.skippit.utils.AuthUtils;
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

@Transactional
@Service
public class RegisterService {
    private static final Set<String> SELF_ASSIGNABLE_ROLES = Set.of(Role.USER, Role.BUSINESS);

    private final RoleService roleService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;

    public RegisterService(
            RoleService roleService,
            UserService userService,
            PasswordEncoder passwordEncoder,
            UserDetailsService userDetailsService
    ) {
        this.roleService = roleService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
    }

    public User createNativeUser(RegisterDto dto) {
        List<Role> roles = findSelfAssignableRoles(dto.getRoles());

        UserDetails userDetails = new UserDetails();
        userDetails.setFirstName(dto.getFirstName());
        userDetails.setLastName(dto.getLastName());
        userDetails = userDetailsService.save(userDetails);

        User user = new User();
        user.setRoles(new HashSet<>(roles));
        user.setUserDetails(userDetails);
        user.setStatus(Status.PENDING);
        user.setLastLogin(ZonedDateTime.now());
        user.getCredentials().setEmail(dto.getEmail().toLowerCase());
        user.getCredentials().setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        user.setConfirmationToken(UUID.randomUUID().toString());
        user = userService.save(user);

        return user;
    }

    public User createSocialUser(String id, String email, String firstName, String lastName, List<String> roles, AuthProvider provider) {
        Set<Role> roleSet = new HashSet<>(findSelfAssignableRoles(roles));

        UserDetails userDetails = new UserDetails();
        userDetails.setFirstName(firstName);
        userDetails.setLastName(lastName);
        userDetails = userDetailsService.save(userDetails);

        User user = new User();
        user.setRoles(roleSet);
        user.setUserDetails(userDetails);
        user.setStatus(Status.ACTIVE);
        user.setLastLogin(ZonedDateTime.now());
        user.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        user.getCredentials().setPassword(AuthUtils.SOCIAL_PASSWORD_SSO);
        user.getCredentials().setSocialId(id, provider);
        user.getCredentials().setSocialEmail(email == null ? null : email.toLowerCase(), provider);
        user = userService.save(user);

        return user;
    }

    private List<Role> findSelfAssignableRoles(List<String> requestedCodes) {
        if (requestedCodes == null) {
            return List.of();
        }
        List<String> codes = requestedCodes.stream().filter(SELF_ASSIGNABLE_ROLES::contains).toList();
        return roleService.findAllByCodes(codes);
    }
}
