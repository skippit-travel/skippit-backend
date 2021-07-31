package com.tnt.skipper.transform;

import com.tnt.skipper.dto.RoleDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.role.PermissionEnum;
import com.tnt.skipper.model.role.Role;

import java.util.Set;

/**
 * @author TnT
 */
public class TransformRole {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformRole() {}

    public static Role get(Long id, String code, String description, Set<PermissionEnum> permissions) {
        Role role = new Role();
        role.setStatus(Status.ACTIVE);
        role.setId(id);
        role.setCode(code);
        role.setDescription(description);
        role.setPermissions(permissions);
        return role;
    }

    public static RoleDto toDto(Role ent) {
        RoleDto dto = new RoleDto();
        dto.setCode(ent.getCode());
        dto.setDescription(ent.getDescription());
        return dto;
    }
}
