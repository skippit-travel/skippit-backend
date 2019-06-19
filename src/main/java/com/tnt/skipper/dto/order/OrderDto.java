package com.tnt.skipper.dto.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class OrderDto extends BaseModelDto {

	protected LocalDateTime insertedAt;
	private UserDto user;

	@NotNull
	private BusinessAccountDto account;

	@NotNull
	private Long eurocents;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate from;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate to;
}
