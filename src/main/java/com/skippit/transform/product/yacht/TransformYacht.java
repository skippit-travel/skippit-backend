package com.skippit.transform.product.yacht;

import com.skippit.dto.product.yacht.YachtDto;
import com.skippit.dto.product.yacht.YachtTeaserDto;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.transform.TransformFile;
import com.skippit.transform.location.TransformLocation;

import java.time.LocalDate;

public class TransformYacht {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYacht() {}

    public static Yacht get(Long id) {
        return Yacht.builder()
                .id(id)
                .build();
    }

    public static YachtTeaserDto toTeaser(Yacht yacht) {
        return YachtTeaserDto.builder()
                .id(yacht.getId())
                .name(yacht.getName())
                .image(TransformFile.toImageFromNausys(yacht.getMainImage()))
//                .base(TransformCharterBase.toDto(yacht.getBase()))
                .insertedAt(yacht.getInsertedAt())
                .build();
    }

    public static YachtDto toDto(Yacht yacht) {
        return toDto(yacht, LocalDate.now(), LocalDate.now());
    }

    public static YachtDto toDto(Yacht yacht, LocalDate from, LocalDate to) {
        LocalDate _from = from != null ? from : LocalDate.now();
        LocalDate _to = to != null ? to : LocalDate.now();

//        YachtCheckInPeriods checkIn = yacht.getCheckInPeriods().stream()
//                .filter(period -> period.getDateFrom().equals(_from) || period.getDateFrom().isBefore(_from))
//                .filter(period -> period.getDateTo().equals(_from) || period.getDateTo().isAfter(_from))
//                .findFirst()
//                .orElse(new YachtCheckInPeriods());
//
//        YachtCheckInPeriods checkOut = yacht.getCheckInPeriods().stream()
//                .filter(period -> period.getDateFrom().equals(_to) || period.getDateFrom().isBefore(_to))
//                .filter(period -> period.getDateTo().equals(_to) || period.getDateTo().isAfter(_to))
//                .findFirst()
//                .orElse(new YachtCheckInPeriods());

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
                .checkInTime(yacht.getCheckInTime())
                .checkOutTime(yacht.getCheckOutTime())
                .checkInDays(yacht.getCheckInDays())
                .checkOutDays(yacht.getCheckOutDays())
                .model(TransformYachtModel.toDto(yacht.getModel()))
//                .base(TransformCharterBase.toDto(yacht.getBase()))
                .sailType(TransformYachtTechnical.toDto(yacht.getSailType()))
                .steeringType(TransformYachtTechnical.toDto(yacht.getSteeringType()))
//                .charterCompany(TransformCharterCompany.toDto(yacht.getCompany()))
                .location(TransformLocation.toDto(yacht.getLocation()))
                .equipment(
                    yacht.getEquipment().stream()
                        .map(TransformEquipment::toDto)
                        .toList()
                )
//                .prices(
//                        yacht.getSeasonSpecificData().get(0)
//                                .getPrices()
//                                .stream()
//                                .map(TransformYacht::toDto)
//                                .toList()
//                )
//                .extraServices(
//                        yacht.getSeasonSpecificData().get(0)
//                                .getServices()
//                                .stream()
//                                .map(TransformYacht::toDto)
//                                .toList()
//                )
//                .extraEquipment(
//                        yacht.getSeasonSpecificData().get(0)
//                                .getAdditionalYachtEquipment()
//                                .stream()
//                                .map(TransformYacht::toDto)
//                                .toList()
//                )
                .images(
                    yacht.getImages().stream()
                        .map(image -> TransformFile.toImageFromNausys(image.getSrc()))
                        .toList()
                )
                .build();
    }
}
