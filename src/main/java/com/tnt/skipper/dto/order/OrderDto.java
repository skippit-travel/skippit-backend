package com.tnt.skipper.dto.order;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.business.profile.ProfileDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.order.BookStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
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

	private UserDto user;
	private BookStatus bookStatus;
	protected LocalDateTime insertedAt;

	@NotNull
	private ProfileDto account;

	@NotNull
    private Long eurocents;
    private Long commission;
    private Long vat;
    private Long total;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate from;

	@NotNull
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate to;
}
