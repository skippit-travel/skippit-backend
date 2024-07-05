package com.tnt.skipper.transform.booking;

import com.tnt.skipper.dto.booking.OfferDto;
import com.tnt.skipper.model.book.Offer;

public class TransformOffer {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformOffer() {}

    /**
     * Converts an instance of Offer to OfferDto.
     *
     * @param offer Offer
     * @return OfferDto
     */
    public static OfferDto toDto(Offer offer) {
        if (offer == null) return null;
        return OfferDto.builder()
                .eurocents(offer.getEurocents())
                .commission(offer.getCommission())
                .vat(offer.getVat())
                .total(offer.getTotal())
                .build();
    }
}
