package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.dto.product.yacht.YachtDto;
import com.tnt.skipper.dto.product.yacht.YachtOptionDto;
import com.tnt.skipper.dto.product.yacht.YachtPriceDto;
import com.tnt.skipper.dto.product.yacht.YachtTeaserDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.*;
import com.tnt.skipper.model.product.yacht.YachtCheckInPeriods;
import com.tnt.skipper.nausys.dto.*;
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

    public static YachtSeason getSeason(YachtSeason.ID id) {
        return YachtSeason.builder()
                .id(id)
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

    public static YachtSeason fromNausys(Long yachtId, NAUSYS_RestYachtSeason dto) {
        return YachtSeason.builder()
                .id(new YachtSeason.ID(yachtId, dto.getSeasonId(), dto.getBaseId(), dto.getLocationId()))
                .yacht(TransformYacht.get(yachtId))
                .season(TransformSeason.get(dto.getSeasonId()))
                .base(TransformCharterBase.get(dto.getBaseId()))
                .location(TransformLocation.getLocation(dto.getLocationId()))
                .build();
    }

    public static YachtPrice fromNausys(YachtSeason.ID seasonId, NAUSYS_RestYachtPrice price) {
        return YachtPrice.builder()
                .yachtSeason(TransformYacht.getSeason(seasonId))
                .nausysId(price.getId())
                .dateFrom(price.getDateFrom())
                .dateTo(price.getDateTo())
                .price(price.getPrice())
                .currency(price.getCurrency())
                .type(price.getType())
                .locationIds(price.getLocationsId())
                .build();
    }

    public static YachtServicePrice fromNausys(YachtSeason.ID seasonId, NAUSYS_RestYachtServicePrice option) {
        return YachtServicePrice.builder()
                .yachtSeason(TransformYacht.getSeason(seasonId))
                .nausysId(option.getId())
                .amount(option.getAmount())
                .currency(option.getCurrency())
                .obligatory(option.getObligatory())
                .description(TransformTranslation.fromNausys(option.getDescription()))
                .amountIsPercentage(option.getAmountIsPercentage())
                .calculationType(CalculationType.fromNausys(option.getCalculationType()))
                .percentageCalculationType(PercentageCalculationType.fromNausys(option.getPercentageCalculationType()))
                .validPeriodFrom(option.getValidPeriodFrom())
                .validPeriodTo(option.getValidPeriodTo())
                .validMinPax(option.getValidMinPax())
                .validMaxPax(option.getValidMaxPax())
                .minimumPrice(option.getMinimumPrice())
                .minDuration(option.getMinDuration())
                .maxDuration(option.getMaxDuration())
                .onRequestOnly(option.getOnRequestOnly())
                .service(TransformService.get(option.getServiceId()))
                .priceMeasure(TransformPriceMeasure.get(option.getPriceMeasureId()))
                .validForBases(option.getValidForBases())
                .build();
    }

    public static YachtAdditionalEquipmentPrice fromNausys(YachtSeason.ID seasonId, NAUSYS_RestYachtAdditionalEquipmentPrice option) {
        return YachtAdditionalEquipmentPrice.builder()
                .yachtSeason(TransformYacht.getSeason(seasonId))
                .nausysId(option.getId())
                .quantity(option.getQuantity())
                .currency(option.getCurrency())
                .amount(option.getAmount())
                .comment(TransformTranslation.fromNausys(option.getComment()))
                .condition(TransformTranslation.fromNausys(option.getCondition()))
                .amountIsPercentage(option.getAmountIsPercentage())
                .calculationType(CalculationType.fromNausys(option.getCalculationType()))
                .percentageCalculationType(PercentageCalculationType.fromNausys(option.getPercentageCalculationType()))
                .minimumPrice(option.getMinimumPrice())
                .minDuration(option.getMinDuration())
                .maxDuration(option.getMaxDuration())
                .equipment(TransformEquipment.get(option.getEquipmentId()))
                .priceMeasure(TransformPriceMeasure.get(option.getPriceMeasureId()))
                .validForBases(option.getValidForBases())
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

    public static YachtPriceDto toDto(YachtPrice price) {
        return YachtPriceDto.builder()
                .id(price.getNausysId())
                .dateFrom(price.getDateFrom())
                .dateTo(price.getDateTo())
                .price(price.getPrice())
                .currency(price.getCurrency())
                .type(price.getType())
                .locationIds(price.getLocationIds())
                .build();
    }

    public static YachtOptionDto toDto(YachtServicePrice option) {
        return YachtOptionDto.builder()
                .id(option.getNausysId())
                .type(OptionType.SERVICE)
                .label(
                        option.getService().getName() != null
                                ? option.getService().getName().getTextEN()
                                : null
                )
                .amount(option.getAmount())
                .priceMeasure(
                        option.getPriceMeasure().getName() != null
                                ? option.getPriceMeasure().getName().getTextEN()
                                : null
                )
                .build();
    }

    public static YachtOptionDto toDto(YachtAdditionalEquipmentPrice option) {
        return YachtOptionDto.builder()
                .id(option.getNausysId())
                .type(OptionType.EQUIPMENT)
                .label(
                    option.getEquipment().getName() != null
                        ? option.getEquipment().getName().getTextEN()
                        : null
                )
                .amount(option.getAmount())
                .priceMeasure(
                    option.getPriceMeasure().getName() != null
                        ? option.getPriceMeasure().getName().getTextEN()
                        : null
                )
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
                .prices(
                    yacht.getSeasonSpecificData().get(0)
                            .getPrices()
                            .stream()
                            .map(TransformYacht::toDto)
                            .toList()
                )
                .extraServices(
                    yacht.getSeasonSpecificData().get(0)
                            .getServices()
                            .stream()
                            .map(TransformYacht::toDto)
                            .toList()
                )
                .extraEquipment(
                    yacht.getSeasonSpecificData().get(0)
                            .getAdditionalYachtEquipment()
                            .stream()
                            .map(TransformYacht::toDto)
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
