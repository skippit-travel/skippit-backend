package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminAreaResponse(
        @NotNull Long id,
        @NotNull Status status,
        String code,
        String keywords,
        Boolean isPort,
        Integer order,
        AdminAreaGroupResponse areaGroup
) {
    public static AdminAreaResponse from(Area area) {
        return new AdminAreaResponse(
                area.getId(),
                area.getStatus(),
                area.getCode(),
                area.getKeywords(),
                area.getIsPort(),
                area.getOrder(),
                AdminAreaGroupResponse.from(area.getAreaGroup())
        );
    }
}
