package com.skippit.transform.product.yacht;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.yacht.YachtDto;
import com.skippit.dto.product.yacht.YachtTeaserDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.book.Offer;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.service.book.BookService;
import com.skippit.service.book.BookServiceFactory;
import com.skippit.transform.TransformFile;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.booking.TransformOffer;
import com.skippit.transform.location.TransformLocation;
import com.skippit.transform.product.TransformProduct;
import com.skippit.utils.ListUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TransformYacht {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYacht() {}

    public static final String[] TEASER = { "id", "name", "mainImage", "insertedAt" };
    public static final String[] ALL = {
            "id", "name", "draught", "enginePower", "fuelTank", "waterTank", "wc", "cabins", "berths", "maxPersons",
            "checkInTime", "checkOutTime", "checkInDays", "checkOutDays", "model", "sailType", "steeringType", "location", "equipment", "images"
    };

    public static Yacht get(Long id) {
        return Yacht.builder()
                .id(id)
                .build();
    }

    public static YachtTeaserDto toTeaser(Yacht yacht, List<LocalDate> days) {
        Offer offer = null;
        if (!ListUtils.isEmpty(days)) {
            BookService bookSkipperService = BookServiceFactory.get(ProductType.YACHT);
            var dates = Optional.ofNullable(yacht.getAvailability())
                    .map(Availability::getDates)
                    .orElse(null);

            offer = bookSkipperService.createOffer(dates, days);
        }

        return YachtTeaserDto.builder()
                .id(yacht.getId())
                .name(yacht.getName())
                .image(TransformFile.toImageFromNausys(yacht.getMainImage()))
//                .base(TransformCharterBase.toDto(yacht.getBase()))
                .insertedAt(yacht.getInsertedAt())
                .offer(TransformOffer.toDto(offer))
                .build();
    }

    public static YachtDto toDto(Yacht yacht, MediaUrls mediaUrls) {
        return toDto(yacht, LocalDate.now(), LocalDate.now(), mediaUrls);
    }

    public static YachtDto toDto(Yacht yacht, TransformOptions options, MediaUrls mediaUrls) {
        return toDto(yacht, LocalDate.now(), LocalDate.now(), options, mediaUrls);
    }

    public static YachtDto toDto(Yacht yacht, LocalDate from, LocalDate to, MediaUrls mediaUrls) {
        return toDto(yacht, from, to, TransformOptions.of(ALL), mediaUrls);
    }

    public static YachtDto toDto(Yacht yacht, LocalDate from, LocalDate to, TransformOptions options, MediaUrls mediaUrls) {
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

        return ((YachtDto) TransformProduct.toDto(yacht, options, mediaUrls)).toBuilder()
                .name(options.has("name") ? yacht.getName() : null)
                .draught(options.has("draught") ? yacht.getDraught() : null)
                .enginePower(options.has("enginePower") ? yacht.getEnginePower() : null)
                .fuelTank(options.has("fuelTank") ? yacht.getFuelTank() : null)
                .waterTank(options.has("waterTank") ? yacht.getWaterTank() : null)
                .wc(options.has("wc") ? yacht.getWc() : null)
                .cabins(options.has("cabins") ? yacht.getCabins() : null)
                .berths(options.has("berths") ? yacht.getBerths() : null)
                .maxPersons(options.has("maxPersons") ? yacht.getMaxPersons() : null)
                .checkInTime(options.has("checkInTime") ? yacht.getCheckInTime() : null)
                .checkOutTime(options.has("checkOutTime") ? yacht.getCheckOutTime() : null)
                .checkInDays(options.has("checkInDays") ? yacht.getCheckInDays() : null)
                .checkOutDays(options.has("checkOutDays") ? yacht.getCheckOutDays() : null)
                .model(options.has("model") ? TransformYachtModel.toDto(yacht.getModel()) : null)
//                .base(TransformCharterBase.toDto(yacht.getBase()))
                .sailType(options.has("sailType") ? TransformYachtTechnical.toDto(yacht.getSailType()) : null)
                .steeringType(options.has("steeringType") ? TransformYachtTechnical.toDto(yacht.getSteeringType()) : null)
//                .charterCompany(TransformCharterCompany.toDto(yacht.getCompany()))
                .location(options.has("location") ? TransformLocation.toDto(yacht.getLocation()) : null)
                .equipment(options.has("equipment") ?
                    yacht.getEquipment().stream()
                        .map(TransformEquipment::toDto)
                        .toList()
                    : null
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
                .image(options.has("mainImage") ? TransformFile.toImageFromNausys(yacht.getMainImage()) : null)
                .images(options.has("images") ?
                    yacht.getImages().stream()
                        .map(image -> TransformFile.toImageFromNausys(image.getSrc()))
                        .toList()
                    : null
                )
                .build();
    }
}
