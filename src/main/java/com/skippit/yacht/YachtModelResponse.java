package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtModelResponse(
        @NotNull Long id,
        String name,
        Float beam,
        Float length,
        Float draught,
        Integer fuelTank,
        Integer waterTank,
        Integer wc,
        Integer cabins,
        Integer displacement,
        YachtCategoryResponse category,
        YachtBuilderResponse builder
) {
    public static YachtModelResponse from(YachtModel model) {
        return new YachtModelResponse(
                model.getId(),
                model.getName(),
                model.getBeam(),
                model.getLength(),
                model.getDraught(),
                model.getFuelTank(),
                model.getWaterTank(),
                model.getWc(),
                model.getCabins(),
                model.getDisplacement(),
                YachtCategoryResponse.from(model.getCategory()),
                YachtBuilderResponse.from(model.getBuilder())
        );
    }
}
