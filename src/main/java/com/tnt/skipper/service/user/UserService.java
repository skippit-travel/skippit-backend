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

/**
 *
 * @author TnT
 *
 */
@Service(UserService.SPRING_KEY)
public class UserService extends AbstractService<User, UserRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.user.UserService";

    private RoleRepository roleRepo;
    private UserRoleAssocRepository userRoleAssocRepo;

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public UserService(
            UserRepository repo,
            RoleRepository roleRepo,
            UserRoleAssocRepository userRoleAssocRepo) {
        super(repo);
        this.roleRepo = roleRepo;
        this.userRoleAssocRepo = userRoleAssocRepo;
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

    /**
     * Add role to the user
     *
     * @param user
     * @return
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
