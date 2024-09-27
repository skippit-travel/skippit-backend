package com.skippit.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.file.ImageDto;
import com.skippit.dto.qualification.QualificationDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CrewQualificationDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

	protected Long id;
	private QualificationDto qualification;
	private String other;
    private ImageDto photo;
}
