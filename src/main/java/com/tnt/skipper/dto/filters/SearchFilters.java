package com.tnt.skipper.dto.filters;

import com.tnt.skipper.model.account.AccountType;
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
public class SearchFilters implements Serializable {

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate from;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate to;

	private List<AccountType> types;
	private List<String> languages;
	private List<String> characters;
	private List<String> workingAreas;
}
