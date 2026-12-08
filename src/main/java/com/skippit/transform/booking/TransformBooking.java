package com.skippit.transform.booking;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.booking.BookingDto;
import com.skippit.feature.messaging.TransformConversation;
import com.skippit.model.book.Booking;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.TransformUser;
import com.skippit.dto.product.ProductTeaserResponse;

public class TransformBooking {
    private TransformBooking() {}

    public static BookingDto toDto(Booking ent, MediaUrls mediaUrls) {
        return TransformBooking.toDto(ent, true, mediaUrls);
    }

    public static BookingDto toDto(Booking ent, boolean includeConversation, MediaUrls mediaUrls) {
        if (ent == null) return null;
        return BookingDto.builder()
                .id(ent.getId())
                .productType(ent.getProductType())
                .insertedAt(ent.getInsertedAt())
                .from(ent.getFrom())
                .to(ent.getTo())
                .guests(ent.getGuests())
                .bookStatus(ent.getBookStatus())
                .paymentStatus(ent.getPaymentStatus())
                .offer(TransformOffer.toDto(ent.getOffer()))
                .user(TransformUser.toDtoMin(ent.getUser()))
                .product(ProductTeaserResponse.from(ent.getProduct(), mediaUrls))
                .isHighSeason(ent.getIsHighSeason())
                .conversation(includeConversation ? TransformConversation.toDto(ent.getConversation(), mediaUrls) : null)
                .cancellation(TransformCancellation.toDto(ent.getCancellation()))
                .build();
    }

    public static BookingDto toBookingDetails(Booking booking, MediaUrls mediaUrls) {
        if (booking == null) return null;
        return TransformBooking.toDto(booking, false, mediaUrls)
                .toBuilder()
                .user(TransformUser.toDto(booking.getUser(), TransformOptions.of(TransformUser.TEASER), mediaUrls))
                .conversation(TransformConversation.toDtoId(booking.getConversation()))
                .build();
    }
}
