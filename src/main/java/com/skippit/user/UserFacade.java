package com.skippit.user;

import com.skippit.push.PushDeviceService;
import com.skippit.skipper.SkipperService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

@Service
public class UserFacade {
    private final UserService userService;
    private final RoleService roleService;
    private final UserDetailsService userDetailsService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final PushDeviceService pushDeviceService;
    private final SkipperService skipperService;

    public UserFacade(
            UserService userService,
            RoleService roleService,
            UserDetailsService userDetailsService,
            RefreshTokenService refreshTokenService,
            PasswordEncoder passwordEncoder,
            PushDeviceService pushDeviceService,
            SkipperService skipperService
    ) {
        this.userService = userService;
        this.roleService = roleService;
        this.userDetailsService = userDetailsService;
        this.refreshTokenService = refreshTokenService;
        this.passwordEncoder = passwordEncoder;
        this.pushDeviceService = pushDeviceService;
        this.skipperService = skipperService;
    }

    public User getUser(Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public User updateName(Long user, String firstName, String lastName) {
        User userDb = userService.findById(user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        UserDetails userDetails = userDb.getUserDetails();

        boolean didUpdate = false;
        if (StringUtils.hasText(firstName) && !firstName.equals(userDetails.getFirstName())) {
            userDetails.setFirstName(firstName);
            didUpdate = true;
        }
        if (StringUtils.hasText(lastName) && !lastName.equals(userDetails.getLastName())) {
            userDetails.setLastName(lastName);
            didUpdate = true;
        }

        if (!didUpdate) return userDb;

        userDetails = userDetailsService.save(userDetails);
        userDb.setUserDetails(userDetails);

        return userDb;
    }

    @Transactional
    public void changePassword(User user, String newPassword) {
        user.getCredentials().setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        userService.save(user);
        refreshTokenService.deleteByUserId(user.getId());
        pushDeviceService.removeAllOf(user.getId());
    }

    @Transactional
    public void delete(Long userId) {
        refreshTokenService.deleteByUserId(userId);
        pushDeviceService.removeAllOf(userId);
        skipperService.deleteAllForUser(userId);
        userService.softDelete(userId);
    }

    public Optional<User> convertToBusiness(Long userId) {
        return userService.findById(userId).map(user -> {
            if (
                user.getRoles()
                    .stream()
                    .map(Role::getCode)
                    .noneMatch(Role.BUSINESS::equals)
            ) {
                var businessRole = roleService.findOneByCode(Role.BUSINESS);
                user.getRoles().add(businessRole);
                return userService.save(user);
            }
            return user;
        });
    }
}
