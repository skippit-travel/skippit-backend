package com.tnt.skipper.dto.filters;

import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.qualification.LicenceType;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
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

	private List<LicenceType> licenceTypes = new ArrayList<>();
	private List<AccountType> types = new ArrayList<>();
	private List<String> languages = new ArrayList<>();
	private List<String> locations = new ArrayList<>();
}
