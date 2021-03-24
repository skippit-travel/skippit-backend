package com.tnt.skipper.model.email;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Locale;

/**
 * @author TnT
 */
@Data
@Embeddable
public class EmailTemplateTest implements Serializable {

	@Column
	private Locale locale;

	@Column
	private String email;

	@Column
	private String params;
}
