package com.skippit.transform.booking;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.booking.BookingDto;
import com.skippit.feature.messaging.TransformConversation;
import com.skippit.model.book.Booking;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.TransformUser;
import com.skippit.transform.product.TransformProduct;

/**
 *
 * @author TnT
 *
 */
public class TransformBooking {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformBooking() {}

	/**
	 * Transform Order to OrderDto
     *
	 * @param ent Booking
	 * @return BookingDto
	 */
	public static BookingDto toDto(Booking ent, MediaUrls mediaUrls) {
        return TransformBooking.toDto(ent, true, mediaUrls);
	}

    /**
     * Transform Order to OrderDto
     *
     * @param ent Order
     * @param includeConversation boolean
     * @return BookingDto
     */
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
                .product(TransformProduct.toTeaser(ent.getProduct(), mediaUrls))
                .isHighSeason(ent.getIsHighSeason())
                .conversation(includeConversation ? TransformConversation.toDto(ent.getConversation(), mediaUrls) : null)
                .cancellation(TransformCancellation.toDto(ent.getCancellation()))
                .build();
    }

    /**
     * Transforms a Booking object into a BookingDto object with additional details.
     * The method uses the TransformBooking.toDto method to create the initial BookingDto object,
     * and then modifies it by setting the user and conversation fields using the TransformUser.toDtoTeaser
     * and TransformConversation.toDtoId methods respectively.
     *
     * @param booking Booking
     * @return BookingDto
     */
    public static BookingDto toBookingDetails(Booking booking, MediaUrls mediaUrls) {
        if (booking == null) return null;
        return TransformBooking.toDto(booking, false, mediaUrls)
                .toBuilder()
                .user(TransformUser.toDto(booking.getUser(), TransformOptions.of(TransformUser.TEASER), mediaUrls))
                .conversation(TransformConversation.toDtoId(booking.getConversation()))
                .build();
    }
}
