package com.tnt.skipper.dto.order;

import com.tnt.skipper.UserDto;
import com.tnt.skipper.dto.account.business.EditBusinessAccountDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Data
public class OrderDto extends BaseModelDto {

	private Double price;
	private UserDto user;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	private LocalDate from;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	private LocalDate to;

	@NotNull
	private EditBusinessAccountDto account;
}
