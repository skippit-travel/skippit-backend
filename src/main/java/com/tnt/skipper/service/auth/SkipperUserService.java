package com.tnt.skipper.service.auth;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AccountStatusUserDetailsChecker;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service that handles logins for native Users
 *
 * @author TnT
 *
 */
@Transactional(propagation= Propagation.REQUIRED)
@Service(value = SkipperUserService.SPRING_KEY)
public class SkipperUserService implements UserDetailsService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.oauth.SkipperUserService";

    @Autowired
    private UserRepository userRepo;

//    private UserService userService;
//    private ArUserService arUserService;
//    private UserRoleAssocService userRoleAssocService;
//
//    /**
//     * Constructor
//     *
//     * @param userService
//     */
//    @Autowired
//    public ExperlyUserService(UserService userService, ArUserService arUserService, UserRoleAssocService userRoleAssocService) {
//        this.userService = userService;
//        this.arUserService = arUserService;
//        this.userRoleAssocService = userRoleAssocService;
//    }

    /**
     *
     * @param email
     * @return
     */
    @Override
    public UserDetails loadUserByUsername(String email) {
        // Find the postgres User
        User user = userRepo.findByEmail(email);
        if ( user == null ) {
            throw new BadCredentialsException("Bad credentials!");
        }

        // Find user Roles
//        List<Role> roles = userRoleAssocService.getRolesByUser(user);
//        Set<GrantedAuthority> grantedAuthorities = roles.stream()
//                .map(role -> new SimpleGrantedAuthority(role.getCode()))
//                .collect(Collectors.toSet());

//        new AccountStatusUserDetailsChecker().check(user);

        return user;
    }
}