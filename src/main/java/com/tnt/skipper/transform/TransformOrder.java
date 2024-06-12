package com.tnt.skipper.transform;

import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.feature.messaging.TransformConversation;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.transform.product.crew.TransformCrew;

/**
 *
 * @author TnT
 *
 */
public class TransformOrder {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformOrder() {}

	/**
	 * Transform Order to OrderDto
     *
	 * @param ent Order
	 * @return OrderDto
	 */
	public static OrderDto toDto(Order ent) {
        return TransformOrder.toDto(ent, true);
	}

    /**
     * Transform Order to OrderDto
     *
     * @param ent Order
     * @param includeConversation boolean
     * @return OrderDto
     */
    public static OrderDto toDto(Order ent, boolean includeConversation) {
        if (ent == null) return null;
        OrderDto dto = new OrderDto();
        dto.setId(ent.getId());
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
