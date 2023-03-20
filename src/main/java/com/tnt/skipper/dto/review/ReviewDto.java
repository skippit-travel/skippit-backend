package com.tnt.skipper.dto.review;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.business.profile.ProfileDto;
import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
	private ProfileDto account;

	@NotNull(message = "validation.error.rating.null")
	@Min(value = 1, message = "validation.error.rating.less-than-min")
	@Max(value = 5, message = "validation.error.rating.more-than-max")
	private Integer rating;

	@NotEmpty(message = "validation.error.description.null")
	private String description;

	private UserDto user;
}
