package com.tnt.skipper.model.email;

import lombok.Data;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Locale;

/**
 * @author TnT
 */
@Data
@Embeddable
public class EmailTemplateTest implements Serializable {

	@Column(name = "test_locale")
	private Locale locale;

	@Column(name = "test_email")
	private String email;

	@Column(name = "test_params")
	private String params;
}
