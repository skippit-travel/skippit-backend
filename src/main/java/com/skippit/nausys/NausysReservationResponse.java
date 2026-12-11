package com.skippit.nausys;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record NausysReservationResponse(Long id, String status, String optionTill) {
    public static NausysReservationResponse from(NausysReservation reservation) {
        if (reservation == null) return null;
        return new NausysReservationResponse(reservation.getNausysId(), reservation.getReservationStatus(), reservation.getOptionTill());
    }
}
