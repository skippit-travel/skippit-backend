package com.skippit.user;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsService extends AbstractService<UserDetails, UserDetailsRepository> {
    public UserDetailsService(UserDetailsRepository repo) {
        super(repo);
    }
}
