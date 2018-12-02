package com.tnt.skipper.service.role;

import com.tnt.skipper.model.role.Permission;
import com.tnt.skipper.repository.role.PermissionRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(PermissionService.SPRING_KEY)
public class PermissionService extends AbstractService<Permission, PermissionRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.role.PermissionService";

    /**
     * Constructor
     *
     * @param repo
     */
    @Autowired
    public PermissionService(PermissionRepository repo) {
        super(repo);
    }
}
