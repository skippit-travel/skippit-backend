package com.skippit.dto.area;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.area.AreaGroup;
import com.skippit.model.base.Status;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminAreaGroupResponse(Long id, Status status, String code) {
    public static AdminAreaGroupResponse from(AreaGroup group) {
        if (group == null) return null;
        return new AdminAreaGroupResponse(group.getId(), group.getStatus(), group.getCode());
    }
}
