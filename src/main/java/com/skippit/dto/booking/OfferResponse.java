package com.skippit.dto.booking;

import com.skippit.model.book.Offer;

public record OfferResponse(Integer amount, Integer commission, Integer vat, Integer total) {
    public static OfferResponse from(Offer offer) {
        if (offer == null) return null;
        return new OfferResponse(offer.getAmount(), offer.getCommission(), offer.getVat(), offer.getTotal());
    }
}
