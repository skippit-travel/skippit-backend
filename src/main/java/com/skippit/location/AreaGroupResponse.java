package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AreaGroupResponse(Long id, String code) {
    public static AreaGroupResponse from(AreaGroup group) {
        return new AreaGroupResponse(group.getId(), group.getCode());
    }
}
