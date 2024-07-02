package com.tnt.skipper.transform;

import com.tnt.skipper.dto.order.BookingDto;
import com.tnt.skipper.feature.messaging.TransformConversation;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.transform.product.crew.TransformCrew;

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
	public static BookingDto toDto(Booking ent) {
        return TransformBooking.toDto(ent, true);
	}

    /**
     * Converts a Booking entity to a BookingDto without including the conversation.
     *
     * @param ent Booking
     * @return BookingDto
     */
    public static BookingDto toDtoNoConversation(Booking ent) {
        return TransformBooking.toDto(ent, false);
    }

    /**
     * Transform Order to OrderDto
     *
     * @param ent Order
     * @param includeConversation boolean
     * @return BookingDto
     */
    public static BookingDto toDto(Booking ent, boolean includeConversation) {
        if (ent == null) return null;
        BookingDto dto = new BookingDto();
        dto.setId(ent.getId());
        dto.setProduct(ent.getProduct());
        dto.setInsertedAt(ent.getInsertedAt());
        dto.setFrom(ent.getFrom());
        dto.setTo(ent.getTo());
        dto.setGuests(ent.getGuests());
        dto.setEurocents(ent.getEurocents());
        dto.setCommission(ent.getCommission());
        dto.setVat(ent.getVat());
        dto.setTotal(ent.getTotal());
        dto.setBookStatus(ent.getBookStatus());
        dto.setPaymentStatus(ent.getPaymentStatus());
        dto.setUser(TransformUser.toDtoMin(ent.getUser()));
        dto.setCrew(TransformCrew.toTeaser(ent.getCrew()));
        if (includeConversation) {
            dto.setConversation(TransformConversation.toDto(ent.getConversation()));
        }
        return dto;
    }
}
