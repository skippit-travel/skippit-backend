package com.tnt.skipper.dto.search;

import com.tnt.skipper.model.account.business.BusinessAccountType;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
public class Filters implements Serializable {
	private static final long serialVersionUID = 1L;

	private List<BusinessAccountType> types;
	private List<String> languages;
	private List<String> characters;
	private List<String> workingAreas;
}
