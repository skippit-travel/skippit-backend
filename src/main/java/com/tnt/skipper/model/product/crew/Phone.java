package com.tnt.skipper.model.product.crew;

import lombok.*;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serial;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Phone implements Serializable {
	@Serial
    private static final long serialVersionUID = 1L;

	@Column(name = "phone_dial_code")
	private String dialCode;

	@Column(name = "phone_raw_value")
	private String rawValue;

	@Column(name = "phone_value")
	private String value;
}
