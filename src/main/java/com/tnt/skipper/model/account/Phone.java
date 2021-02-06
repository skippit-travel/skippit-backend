package com.tnt.skipper.model.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@Builder(toBuilder = true)
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class Phone implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(name = "phone_dial_code")
	private String dialCode;

	@Column(name = "phone_raw_value")
	private String rawValue;

	@Column(name = "phone_value")
	private String value;
}
