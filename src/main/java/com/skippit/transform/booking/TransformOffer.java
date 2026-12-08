package com.skippit.transform.booking;

import com.skippit.dto.booking.OfferDto;
import com.skippit.model.book.Offer;

public class TransformOffer {
    private TransformOffer() {}

    public static OfferDto toDto(Offer offer) {
        if (offer == null) return null;
        return OfferDto.builder()
                .amount(offer.getAmount())
                .commission(offer.getCommission())
                .vat(offer.getVat())
                .total(offer.getTotal())
                .build();
    }
}
