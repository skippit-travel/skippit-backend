package com.skippit.transform.product.yacht;

import com.skippit.dto.product.yacht.YachtBuilderDto;
import com.skippit.dto.product.yacht.YachtCategoryDto;
import com.skippit.dto.product.yacht.YachtModelDto;
import com.skippit.model.product.yacht.YachtBuilder;
import com.skippit.model.product.yacht.YachtCategory;
import com.skippit.model.product.yacht.YachtModel;

import java.util.Locale;

public class TransformYachtModel {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYachtModel() {}

    public static YachtCategoryDto toDto(YachtCategory category) {
        return YachtCategoryDto.builder()
                .id(category.getId())
                // TODO: Receive locale in params and choose the correct text
                .name(category.getName().get(Locale.ENGLISH))
                .build();
    }

    public static YachtBuilderDto toDto(YachtBuilder builder) {
        return YachtBuilderDto.builder()
                .id(builder.getId())
                .name(builder.getName())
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
}
