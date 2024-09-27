package com.skippit.nausys.util.transform.clone;

import com.skippit.model.base.Status;
import com.skippit.nausys.dto.*;
import com.skippit.nausys.model.*;
import com.skippit.nausys.util.transform.*;
import com.skippit.transform.TransformFile;

public class TransformNssYacht {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformNssYacht() {}

    public static NssYacht get(Long id) {
        return NssYacht.builder()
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
                .nssYacht(TransformNssYacht.get(yachtId))
                .season(TransformSeason.get(dto.getSeasonId()))
                .base(TransformCharterBase.get(dto.getBaseId()))
                .location(TransformNssLocation.getLocation(dto.getLocationId()))
                .build();
    }

    public static NssYachtPrice fromNausys(YachtSeason.ID seasonId, NAUSYS_RestYachtPrice price) {
        return NssYachtPrice.builder()
                .yachtSeason(TransformNssYacht.getSeason(seasonId))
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
                .yachtSeason(TransformNssYacht.getSeason(seasonId))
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
                .yachtSeason(TransformNssYacht.getSeason(seasonId))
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
                .equipment(TransformNssEquipment.get(option.getEquipmentId()))
                .priceMeasure(TransformPriceMeasure.get(option.getPriceMeasureId()))
                .validForBases(option.getValidForBases())
                .build();
    }

    public static NssYacht fromNausys(NAUSYS_RestYacht dto) {
        return NssYacht.builder()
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
                        .map(TransformNssYacht::fromNausys)
                        .toList()
                )
                .mainImage(dto.getMainPictureUrl())
                .images(dto.getPictures().stream()
                        .map(TransformFile::toNssYachtImage)
                        .toList()
                )
                .company(TransformCharterCompany.get(dto.getCompanyId()))
                .base(TransformCharterBase.get(dto.getBaseId()))
                .sailType(TransformNssYachtTechnical.getSailType(dto.getSailTypeId()))
                .steeringType(TransformNssYachtTechnical.getSteeringType(dto.getSteeringTypeId()))
                .location(TransformNssLocation.getLocation(dto.getLocationId()))
                .model(TransformNssYachtModel.get(dto.getYachtModelId()))
                .build();
    }
}
