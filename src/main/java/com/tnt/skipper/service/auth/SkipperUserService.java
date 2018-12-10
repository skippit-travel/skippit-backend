package com.tnt.skipper.service.auth;

import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service that handles logins for native Users
 *
 * @author TnT
 *
 */
@Primary
@Transactional(propagation= Propagation.REQUIRED)
@Service(value = SkipperUserService.SPRING_KEY)
public class SkipperUserService implements UserDetailsService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.oauth.SkipperUserService";

    private Logger logger = LoggerFactory.getLogger(SkipperUserService.class);

    private UserRepository userRepo;
    @Autowired private PasswordEncoder passwordEncoder;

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
        Set<Role> roles = user.getRoles();
        if ( !ListUtils.isEmpty(roles) ) {
            Set<GrantedAuthority> grantedAuthorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority(role.getCode()))
                    .collect(Collectors.toSet());
            user.setAuthorities(grantedAuthorities);
        }

        return user;
    }
}