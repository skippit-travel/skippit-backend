package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.role.Role;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record RoleResponse(String code, String description) {
    public static RoleResponse from(Role role) {
        return new RoleResponse(role.getCode(), role.getDescription());
    }
}
