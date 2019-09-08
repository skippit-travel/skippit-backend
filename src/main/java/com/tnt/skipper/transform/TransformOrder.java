package com.tnt.skipper.transform;

import com.tnt.skipper.dto.order.OrderDto;
import com.tnt.skipper.model.order.Order;

/**
 *
 * @author TnT
 *
 */
public class TransformOrder {

	/**
	 *
	 * @param dto
	 * @return
	 */
	public static Order fromDto(OrderDto dto) {
		Order ent = new Order();
		ent.setFrom(dto.getFrom());
		ent.setTo(dto.getTo());
		ent.setEurocents(dto.getEurocents());
		ent.setAccount(TransformBusinessAccount.fromDto(dto.getAccount()));
		return ent;
	}

	/**
	 *
	 * @param ent
	 * @return
	 */
	public static OrderDto toDto(Order ent) {
		OrderDto dto = new OrderDto();
		dto.setId(ent.getId());
		dto.setInsertedAt(ent.getInsertedAt());
		dto.setFrom(ent.getFrom());
		dto.setTo(ent.getTo());
		dto.setEurocents(ent.getEurocents());
		dto.setBookStatus(ent.getBookStatus());
		dto.setUser(TransformUser.toDto(ent.getUser()));
		dto.setAccount(TransformBusinessAccount.toDto(ent.getAccount()));
		return dto;
	}
}
