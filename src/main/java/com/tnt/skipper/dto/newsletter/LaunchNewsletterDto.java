package com.tnt.skipper.dto.newsletter;

import com.tnt.skipper.model.product.crew.CrewType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LaunchNewsletterDto {

	@NotEmpty
	private String email;

	@NotEmpty
	private List<CrewType> crewTypes;
}
