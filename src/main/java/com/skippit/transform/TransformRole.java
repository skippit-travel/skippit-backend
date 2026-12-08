package com.skippit.transform;

import com.skippit.dto.RoleDto;
import com.skippit.model.role.Role;

public class TransformRole {
    private TransformRole() {}

    public static RoleDto toDto(Role ent) {
        RoleDto dto = new RoleDto();
        dto.setCode(ent.getCode());
        dto.setDescription(ent.getDescription());
        return dto;
    }
}
