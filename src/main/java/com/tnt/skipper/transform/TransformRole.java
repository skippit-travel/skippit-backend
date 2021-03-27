package com.tnt.skipper.transform;

import com.tnt.skipper.dto.RoleDto;
import com.tnt.skipper.model.role.Role;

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
