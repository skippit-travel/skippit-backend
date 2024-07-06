package com.skippit.service.user;

import com.skippit.model.user.UserDetails;
import com.skippit.repository.user.UserDetailsRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(UserDetailsService.SPRING_KEY)
public class UserDetailsService extends AbstractService<UserDetails, UserDetailsRepository> {
    public static final String SPRING_KEY = "com.skippit.service.user.UserDetailsService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public UserDetailsService(UserDetailsRepository repo) {
        super(repo);
    }
}
