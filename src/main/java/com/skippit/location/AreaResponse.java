package com.skippit.location;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AreaResponse(
        Long id,
        String code,
        String keywords,
        Boolean isPort,
        Integer order,
        AdminAreaGroupResponse areaGroup
) {
    public static AreaResponse from(Area area) {
        return new AreaResponse(
                area.getId(),
                area.getCode(),
                area.getKeywords(),
                area.getIsPort(),
                area.getOrder(),
                AdminAreaGroupResponse.from(area.getAreaGroup())
        );
    }
}
