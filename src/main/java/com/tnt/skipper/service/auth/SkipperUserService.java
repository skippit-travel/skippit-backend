package com.tnt.skipper.service.auth;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

    private Logger logger = LoggerFactory.getLogger(SkipperUserService.class);

    private UserRepository userRepo;

    /**
     * Constructor
     *
     * @param userRepo
     */
    @Autowired
    public SkipperUserService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }


    /**
     *
     * @param email
     * @return
     */
    @Override
    public UserDetails loadUserByUsername(String email) {
        logger.info("User " + email + " authentication request");

        // Find the postgres User
        User user = userRepo.findByEmail(email);
        if ( user == null ) {
            logger.info("Could not find user: " + email);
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