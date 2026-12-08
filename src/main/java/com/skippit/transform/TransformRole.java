package com.skippit.transform;

import com.skippit.dto.RoleDto;
import com.skippit.model.base.Status;
import com.skippit.model.role.PermissionEnum;
import com.skippit.model.role.Role;

import java.util.Set;

/**
 * @author TnT
 */
public class TransformRole {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformRole() {}

    public static RoleDto toDto(Role ent) {
        RoleDto dto = new RoleDto();
        dto.setCode(ent.getCode());
        dto.setDescription(ent.getDescription());
        return dto;
    }
}
