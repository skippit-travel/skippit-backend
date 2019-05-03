package com.tnt.skipper.dto.search;

import com.tnt.skipper.model.account.business.BusinessAccountType;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
public class Filters implements Serializable {
	private static final long serialVersionUID = 1L;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	private LocalDate date;
	private Integer days;
	private List<BusinessAccountType> types;
	private List<String> languages;
	private List<String> characters;
	private List<String> workingAreas;
}
