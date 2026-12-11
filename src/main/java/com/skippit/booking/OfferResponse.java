package com.skippit.booking;

import jakarta.validation.constraints.NotNull;

public record OfferResponse(@NotNull Integer amount, @NotNull Integer commission, @NotNull Integer vat, @NotNull Integer total) {
    public static OfferResponse from(Offer offer) {
        if (offer == null) return null;
        return new OfferResponse(offer.getAmount(), offer.getCommission(), offer.getVat(), offer.getTotal());
    }
}
