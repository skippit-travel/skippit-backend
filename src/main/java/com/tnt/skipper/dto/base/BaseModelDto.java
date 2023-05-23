package com.tnt.skipper.dto.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.model.base.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(of = { "id" })
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BaseModelDto implements Serializable {
	@Serial
    private static final long serialVersionUID = 1L;

	private Long id;
	private Status status;
	private LocalDateTime insertedAt;

	public BaseModelDto(Long id) {
		this.id = id;
	}
}
