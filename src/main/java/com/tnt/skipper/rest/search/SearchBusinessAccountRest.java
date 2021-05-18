package com.tnt.skipper.rest.search;

import com.tnt.skipper.dto.account.business.AccountTeaserDto;
import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.transform.TransformAccount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/search/business-accounts")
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

	/**
	 * Fetch skipper profile by id
	 *
	 * @param id The id of the profile to fetch
	 * @return The found profile
	 */
	@GetMapping(value = "/{id}")
	public ResponseEntity<Object> get(@PathVariable Long id) {
		Account account = accountService.getActiveById(id);
		if ( account == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(HttpStatus.NOT_FOUND);
		}
		return ResponseEntity.ok(TransformAccount.toSkipper(account));
	}
}
