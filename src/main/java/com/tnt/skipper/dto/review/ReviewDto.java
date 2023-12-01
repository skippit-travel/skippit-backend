package com.tnt.skipper.dto.review;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.product.crew.CrewDto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
public class ReviewDto implements Serializable {
	@Serial
    private static final long serialVersionUID = 1L;

	private Long id;
	private CrewDto crew;

	@NotNull(message = "validation.error.rating.null")
	@Min(value = 1, message = "validation.error.rating.less-than-min")
	@Max(value = 5, message = "validation.error.rating.more-than-max")
	private Integer rating;

	@NotEmpty(message = "validation.error.description.null")
	private String description;

	private UserDto user;
}
