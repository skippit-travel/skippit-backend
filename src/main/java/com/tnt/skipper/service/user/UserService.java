package com.tnt.skipper.service.user;

import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.role.UserRoleAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.role.RoleRepository;
import com.tnt.skipper.repository.role.UserRoleAssocRepository;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Service(UserService.SPRING_KEY)
public class UserService extends AbstractService<User, UserRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.user.UserService";

    private final RoleRepository roleRepo;
    private final UserRoleAssocRepository userRoleAssocRepo;

    /**
     * Constructor
     *
     * @param repo UserRepository
     * @param roleRepo RoleRepository
     * @param userRoleAssocRepo UserRoleAssocRepository
     */
    @Autowired
    public UserService(
            UserRepository repo,
            RoleRepository roleRepo,
            UserRoleAssocRepository userRoleAssocRepo
    ) {
        super(repo);
        this.roleRepo = roleRepo;
        this.userRoleAssocRepo = userRoleAssocRepo;
    }

    /**
     * Find user by email
     *
     * @param email Email for which to find user
     * @return The found user
     */
    public Optional<User> findByEmail(String email) {
        return getRepo().findByEmail(email);
    }

    /**
     * Find user by confirmation token
     *
     * @param token Token for which to find user
     * @return The found user
     */
    public User findByConfirmationToken(String token) {
        return getRepo().findByConfirmationToken(token);
    }

    /**
     * Find user by forgot password token
     *
     * @param forgotPasswordToken Forgot password token
     * @return The found user
     */
    public Optional<User> findByForgotPasswordToken(String forgotPasswordToken) {
        return getRepo().findByForgotPasswordToken(forgotPasswordToken);
    }

    /**
     * Add role to the user
     *
     * @param user The user in which to add role
     * @param roleName Role to be added to user
     * @return Was it successful
     */
    public boolean addRole(User user, String roleName) {
        Role role = roleRepo.findOneByCode(roleName);

        UserRoleAssoc userRoleAssoc = new UserRoleAssoc();
        userRoleAssoc.setRole(role);
        userRoleAssoc.setUser(user);
        userRoleAssocRepo.save(userRoleAssoc);

        return true;
    }
}
