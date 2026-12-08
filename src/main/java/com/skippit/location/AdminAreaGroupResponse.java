package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminAreaGroupResponse(Long id, Status status, String code) {
    public static AdminAreaGroupResponse from(AreaGroup group) {
        if (group == null) return null;
        return new AdminAreaGroupResponse(group.getId(), group.getStatus(), group.getCode());
    }
}
