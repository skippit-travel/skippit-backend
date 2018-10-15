package com.tnt.skipper.service.user;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(UserService.SPRING_KEY)
public class UserService extends AbstractService<User, UserRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.user.UserService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public UserService(UserRepository repo) {
        super(repo);
    }

    /**
     * Find user by email
     *
     * @param email
     * @return
     */
    public User findByEmail(String email) {
        return getRepo().findByEmail(email);
    }

    /**
     * Find user by confirmation token
     *
     * @param token
     * @return
     */
    public User findByConfirmationToken(String token) {
        return getRepo().findByConfirmationToken(token);
    }
}
