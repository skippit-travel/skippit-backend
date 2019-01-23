package com.tnt.skipper.dto.order;

import com.tnt.skipper.UserDto;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Data
public class OrderDto extends BaseModelDto {

	@NotNull
	private LocalDate from;

	@NotNull
	private LocalDate to;

	@NotNull
	private Double price;

	private UserDto user;

	@NotNull
	private BusinessAccountDto account;
}
