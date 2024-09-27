package com.skippit.nausys.util.transform.clone;

import com.skippit.model.base.Status;
import com.skippit.nausys.dto.NAUSYS_RestYachtBuilder;
import com.skippit.nausys.dto.NAUSYS_RestYachtCategory;
import com.skippit.nausys.dto.NAUSYS_RestYachtModel;
import com.skippit.nausys.model.NssYachtBuilder;
import com.skippit.nausys.model.NssYachtCategory;
import com.skippit.nausys.model.NssYachtModel;
import com.skippit.nausys.util.transform.TransformTranslation;

public class TransformNssYachtModel {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformNssYachtModel() {}

    public static NssYachtModel get(Long id) {
        return NssYachtModel.builder()
                .nausysId(id)
                .build();
    }

    public static NssYachtCategory getCategory(Long id) {
        return NssYachtCategory.builder()
                .nausysId(id)
                .build();
    }

    public static NssYachtBuilder getBuilder(Long id) {
        return NssYachtBuilder.builder()
                .nausysId(id)
                .build();
    }

    public static NssYachtModel fromNausys(NAUSYS_RestYachtModel dto) {
        return NssYachtModel.builder()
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
                .category(TransformNssYachtModel.getCategory(dto.getYachtCategoryId()))
                .builder(TransformNssYachtModel.getBuilder(dto.getYachtBuilderId()))
                .build();
    }

    public static NssYachtCategory fromNausys(NAUSYS_RestYachtCategory dto) {
        return NssYachtCategory.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }

    public static NssYachtBuilder fromNausys(NAUSYS_RestYachtBuilder dto) {
        return NssYachtBuilder.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName())
                .build();
    }
}
