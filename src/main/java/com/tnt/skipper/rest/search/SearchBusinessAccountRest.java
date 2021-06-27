package com.tnt.skipper.rest.search;

import com.tnt.skipper.dto.account.business.AccountTeaserDto;
import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.service.account.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/search/profiles")
public class SearchBusinessAccountRest {

	private final AccountService accountService;

	/**
	 * Constructor
	 *
	 * @param accountService AccountService
	 */
	@Autowired
	public SearchBusinessAccountRest(AccountService accountService) {
		this.accountService = accountService;
	}

	/**
	 * Search skipper profiles
	 *
	 * @param searchFilters Search filters
	 * @param pageFilters Page filters
	 * @return The list of found profiles
	 */
	@GetMapping
	public ResponseEntity<Page<AccountTeaserDto>> search(
			SearchFilters searchFilters,
			PageFilters pageFilters,
			@RequestParam(defaultValue = "insertedAt:ASC") String[] sort
	) {
		Page<AccountTeaserDto> accounts = accountService.search(searchFilters, pageFilters, sort);
		return ResponseEntity.ok(accounts);
	}
}
