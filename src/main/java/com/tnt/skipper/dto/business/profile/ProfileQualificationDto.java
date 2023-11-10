package com.tnt.skipper.dto.business.profile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.qualification.QualificationDto;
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
public class ProfileQualificationDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

	protected Long id;
	private QualificationDto qualification;
	private String other;
    private FileDto photo;
}
