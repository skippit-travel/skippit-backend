package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.yacht.YachtBuilderDto;
import com.tnt.skipper.dto.product.yacht.YachtCategoryDto;
import com.tnt.skipper.dto.product.yacht.YachtModelDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.yacht.YachtBuilder;
import com.tnt.skipper.model.product.yacht.YachtCategory;
import com.tnt.skipper.model.product.yacht.YachtModel;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtBuilder;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtCategory;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtModel;

public class TransformYachtModel {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYachtModel() {}

    public static YachtModel get(Long id) {
        return YachtModel.builder()
                .nausysId(id)
                .build();
    }

    public static YachtCategory getCategory(Long id) {
        return YachtCategory.builder()
                .nausysId(id)
                .build();
    }

    public static YachtBuilder getBuilder(Long id) {
        return YachtBuilder.builder()
                .nausysId(id)
                .build();
    }

    public static YachtModel fromNausys(NAUSYS_RestYachtModel dto) {
        return YachtModel.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName())
                .beam(dto.getBeam())
                .length(dto.getLoa())
                .draught(dto.getDraft())
                .fuelTank(dto.getFuelTank())
                .waterTank(dto.getWaterTank())
                .wc(dto.getWc())
                .cabins(dto.getCabins())
                .displacement(dto.getDisplacement())
                .category(TransformYachtModel.getCategory(dto.getYachtCategoryId()))
                .builder(TransformYachtModel.getBuilder(dto.getYachtBuilderId()))
                .build();
    }

    public static YachtCategory fromNausys(NAUSYS_RestYachtCategory dto) {
        return YachtCategory.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName().getTextEN())
                .build();
    }

    public static YachtBuilder fromNausys(NAUSYS_RestYachtBuilder dto) {
        return YachtBuilder.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName())
                .build();
    }

    public static YachtModelDto toDto(YachtModel model) {
        return YachtModelDto.builder()
                .id(model.getId())
                .name(model.getName())
                .beam(model.getBeam())
                .length(model.getLength())
                .draught(model.getDraught())
                .fuelTank(model.getFuelTank())
                .waterTank(model.getWaterTank())
                .wc(model.getWc())
                .cabins(model.getCabins())
                .displacement(model.getDisplacement())
                .category(TransformYachtModel.toDto(model.getCategory()))
                .builder(TransformYachtModel.toDto(model.getBuilder()))
                .build();
    }

    public static YachtCategoryDto toDto(YachtCategory category) {
        return YachtCategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }

    public static YachtBuilderDto toDto(YachtBuilder builder) {
        return YachtBuilderDto.builder()
                .id(builder.getId())
                .name(builder.getName())
                .build();
    }
}
