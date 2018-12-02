package com.tnt.skipper.service.user;

import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.repository.user.UserDetailsRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(UserDetailsService.SPRING_KEY)
public class UserDetailsService extends AbstractService<UserDetails, UserDetailsRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.user.UserDetailsService";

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
