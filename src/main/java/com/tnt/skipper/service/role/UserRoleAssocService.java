package com.tnt.skipper.service.role;

import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.role.UserRoleAssoc;
import com.tnt.skipper.repository.role.UserRoleAssocRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(UserRoleAssocService.SPRING_KEY)
public class UserRoleAssocService extends AbstractService<UserRoleAssoc, UserRoleAssocRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.role.UserRoleAssocService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public UserRoleAssocService(UserRoleAssocRepository repo) {
        super(repo);
    }

    /**
     *
     * @param id
     * @return
     */
    public List<Role> getRolesByUserId(Long id) {
        return getRepo().findAllByUserId(id)
                .stream()
                .map(UserRoleAssoc::getRole)
                .collect(Collectors.toList());
    }
}
