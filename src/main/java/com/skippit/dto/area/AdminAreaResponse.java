package com.skippit.dto.area;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.area.Area;
import com.skippit.model.base.Status;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminAreaResponse(
        Long id,
        Status status,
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
