package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.yacht.YachtDto;
import com.tnt.skipper.dto.product.yacht.YachtTeaserDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.model.product.YachtSeason;
import com.tnt.skipper.model.product.yacht.YachtCheckInPeriods;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYacht;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtCheckInPeriod;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtSeason;
import com.tnt.skipper.transform.TransformFile;

import java.time.LocalDate;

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

    public static YachtCheckInPeriods fromNausys(NAUSYS_RestYachtCheckInPeriod period) {
        return YachtCheckInPeriods.builder()
                .dateFrom(period.getDateFrom())
                .dateTo(period.getDateTo())
                .checkInDays(period.getCheckInDays())
                .checkOutDays(period.getCheckOutDays())
                .checkInTime(period.getCheckInTime())
                .checkOutTime(period.getCheckOutTime())
                .build();
    }

    public static YachtSeason fromNausys(NAUSYS_RestYachtSeason season) {
        return YachtSeason.builder()
                .season(TransformSeason.get(season.getSeasonId()))
                .base(TransformCharterBase.get(season.getBaseId()))
                .location(TransformLocation.getLocation(season.getLocationId()))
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
                .checkInPeriods(dto.getCheckInPeriods().stream()
                        .map(TransformYacht::fromNausys)
                        .toList()
                )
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
                .seasonSpecificData(
                    dto.getSeasonSpecificData().stream()
                        .map(TransformYacht::fromNausys)
                        .toList()
                )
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
        return toDto(yacht, LocalDate.now(), LocalDate.now());
    }

    public static YachtDto toDto(Yacht yacht, LocalDate from, LocalDate to) {
        LocalDate _from = from != null ? from : LocalDate.now();
        LocalDate _to = to != null ? to : LocalDate.now();

        YachtCheckInPeriods checkIn = yacht.getCheckInPeriods().stream()
                .filter(period -> period.getDateFrom().equals(_from) || period.getDateFrom().isBefore(_from))
                .filter(period -> period.getDateTo().equals(_from) || period.getDateTo().isAfter(_from))
                .findFirst()
                .orElse(new YachtCheckInPeriods());

        YachtCheckInPeriods checkOut = yacht.getCheckInPeriods().stream()
                .filter(period -> period.getDateFrom().equals(_to) || period.getDateFrom().isBefore(_to))
                .filter(period -> period.getDateTo().equals(_to) || period.getDateTo().isAfter(_to))
                .findFirst()
                .orElse(new YachtCheckInPeriods());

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
                .checkInTime(checkIn.getCheckInTime())
                .checkOutTime(checkOut.getCheckOutTime())
                .checkInDays(checkIn.getCheckInDays())
                .checkOutDays(checkOut.getCheckOutDays())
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
