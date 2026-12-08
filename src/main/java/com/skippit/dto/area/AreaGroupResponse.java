package com.skippit.dto.area;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.area.AreaGroup;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AreaGroupResponse(Long id, String code) {
    public static AreaGroupResponse from(AreaGroup group) {
        return new AreaGroupResponse(group.getId(), group.getCode());
    }
}
