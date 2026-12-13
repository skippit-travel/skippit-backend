package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.OfferResponse;
import com.skippit.location.PlaceResponse;
import com.skippit.location.PlaceTree;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtTripResponse(
        @NotNull PlaceResponse departure,
        PlaceResponse returnPoint,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        @NotNull OfferResponse offer
) {
    public static YachtTripResponse from(YachtOffers.YachtOffer found, PlaceTree tree, Locale locale) {
        YachtSchedule schedule = found.schedule();
        return new YachtTripResponse(
                tree.response(schedule.getDeparture().getId(), locale),
                schedule.getReturnPoint() == null ? null : tree.response(schedule.getReturnPoint().getId(), locale),
                schedule.getCheckInTime(),
                schedule.getCheckOutTime(),
                OfferResponse.from(found.offer())
        );
    }
}
