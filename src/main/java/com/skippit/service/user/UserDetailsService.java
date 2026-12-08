package com.skippit.service.user;

import com.skippit.model.user.UserDetails;
import com.skippit.repository.user.UserDetailsRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsService extends AbstractService<UserDetails, UserDetailsRepository> {
    public UserDetailsService(UserDetailsRepository repo) {
        super(repo);
    }
}
