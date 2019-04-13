package com.tnt.skipper.dto.review;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
public class ReviewDto implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;
	private BusinessAccountDto account;

	@NotNull(message = "validation.error.rating.null")
	@Min(value = 1, message = "validation.error.rating.less-than-min")
	@Max(value = 5, message = "validation.error.rating.more-than-max")
	private Integer rating;

	@NotEmpty(message = "validation.error.descr.null")
	private String descr;

	private UserDto user;
}
