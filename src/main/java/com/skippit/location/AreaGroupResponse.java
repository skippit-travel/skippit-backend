package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AreaGroupResponse(@NotNull Long id, @NotNull String code) {
    public static AreaGroupResponse from(AreaGroup group) {
        return new AreaGroupResponse(group.getId(), group.getCode());
    }
}
