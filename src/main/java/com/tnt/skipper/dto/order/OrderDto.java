package com.tnt.skipper.dto.order;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;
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
