package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.yacht.YachtDto;
import com.tnt.skipper.dto.product.yacht.YachtTeaserDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYacht;
import com.tnt.skipper.transform.TransformFile;

public class TransformYacht {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYacht() {}

    public static Yacht get(Long id) {
        return Yacht.builder()
                .nausysId(id)
                .build();
    }

    public static Yacht fromNausys(NAUSYS_RestYacht dto) {
        return Yacht.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName())
                .draught(dto.getDraft())
                .enginePower(dto.getEnginePower())
                .genoaTypeId(dto.getGenoaTypeId())
                .fuelTank(dto.getFuelTank())
                .waterTank(dto.getWaterTank())
                .wc(dto.getWc())
                .cabins(dto.getCabins())
                .berths(dto.getBerthsTotal())
                .maxPersons(dto.getMaxPersons())
                .checkInTime(dto.getCheckInPeriods().get(0).getCheckInTime())
                .checkOutTime(dto.getCheckInPeriods().get(0).getCheckOutTime())
                .checkInDay(dto.getCheckInPeriods().get(0).getCheckInDay())
                .checkOutDay(dto.getCheckInPeriods().get(0).getCheckOutDay())
                .mainImage(dto.getMainPictureUrl())
                .images(dto.getPictures().stream()
                        .map(TransformFile::fromNausys)
                        .toList()
                )
                .company(TransformCharterCompany.get(dto.getCompanyId()))
                .base(TransformCharterBase.get(dto.getBaseId()))
                .sailType(TransformYachtTechnical.getSailType(dto.getSailTypeId()))
                .steeringType(TransformYachtTechnical.getSteeringType(dto.getSteeringTypeId()))
                .location(TransformLocation.getLocation(dto.getLocationId()))
                .model(TransformYachtModel.get(dto.getYachtModelId()))
                .build();
    }

    public static YachtTeaserDto toTeaser(Yacht yacht) {
        return YachtTeaserDto.builder()
                .id(yacht.getId())
                .name(yacht.getName())
                .image(TransformFile.toImageFromNausys(yacht.getMainImage()))
                .base(TransformCharterBase.toDto(yacht.getBase()))
                .insertedAt(yacht.getInsertedAt())
                .build();
    }

    public static YachtDto toDto(Yacht yacht) {
        return YachtDto.builder()
                .id(yacht.getId())
                .name(yacht.getName())
                .draught(yacht.getDraught())
                .enginePower(yacht.getEnginePower())
                .fuelTank(yacht.getFuelTank())
                .waterTank(yacht.getWaterTank())
                .wc(yacht.getWc())
                .cabins(yacht.getCabins())
                .berths(yacht.getBerths())
                .maxPersons(yacht.getMaxPersons())
                .model(TransformYachtModel.toDto(yacht.getModel()))
                .base(TransformCharterBase.toDto(yacht.getBase()))
                .sailType(TransformYachtTechnical.toDto(yacht.getSailType()))
                .steeringType(TransformYachtTechnical.toDto(yacht.getSteeringType()))
//                .charterCompany(TransformCharterCompany.toDto(yacht.getCompany()))
                .equipment(
                    yacht.getEquipment().stream()
                        .map(TransformEquipment::toDto)
                        .toList()
                )
                .images(
                    yacht.getImages().stream()
                        .map(image -> TransformFile.toImageFromNausys(image.getSrc()))
                        .toList()
                )
                .build();
    }
}
