package com.tnt.skipper.transform;

import com.tnt.skipper.dto.RoleDto;
import com.tnt.skipper.model.role.Role;

/**
 *
 * @author TnT
 *
 */
public class TransformRole {

    public static RoleDto toDto(Role ent) {
        RoleDto dto = new RoleDto();
        dto.setCode(ent.getCode());
        dto.setDescr(ent.getDescr());
        return dto;
    }
}
