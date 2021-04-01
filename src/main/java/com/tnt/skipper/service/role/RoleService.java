package com.tnt.skipper.service.role;

import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.repository.role.RoleRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Tnt
 */
@Service(RoleService.SPRING_KEY)
public class RoleService extends AbstractService<Role, RoleRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.role.RoleService";

    /**
     * Constructor
     *
     * @param repo RoleRepository
     */
    @Autowired
    public RoleService(RoleRepository repo) {
        super(repo);
    }

    /**
     * Find Role by code
     *
     * @param code Code to find Role
     * @return The found role
     */
    public Role findOneByCode(String code) {
        return getRepo().findOneByCode(code);
    }

    /**
     * Find Roles by codes
     *
     * @param codes Codes to find Roles for
     * @return The found roles
     */
    public List<Role> findAllByCodes(List<String> codes) {
        return getRepo().findAllByCodeIn(codes);
    }
}
