package com.tnt.skipper.rest.search;

import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.dto.account.business.AccountTeaserDto;
import com.tnt.skipper.dto.search.Filters;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.transform.TransformAccount;
import com.tnt.skipper.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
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
	 * @param filters Search filters
	 * @param page Page to fetch
	 * @param size Elements in page
	 * @return The list of found profiles
	 */
	@GetMapping
	public ResponseEntity<Page<AccountTeaserDto>> search(
			Filters filters,
			@RequestParam(name = "page", required = false) Integer page,
			@RequestParam(name = "size", required = false) Integer size
	) {
		Page<AccountTeaserDto> accounts = accountService.search(filters, page != null ? page : 0, size != null ? size : 6);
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

	/**
	 * Get pricing for skipper profile
	 *
	 * @param id Skipper id for which to check pricing
	 * @param daysCount Count of days
	 * @param date Start date
	 * @return The calculated pricing
	 */
	@GetMapping(value = "/price/{id}", params = {"days", "date"})
	public ResponseEntity<Long> get(
			@PathVariable("id") Long id,
			@RequestParam("days") Integer daysCount,
			@RequestParam("date")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate date
	) {

		LocalDate stop = date.plusDays(daysCount - 1L);
		List<LocalDate> days = DateUtils.getDateRange(date, stop);

		Long price = accountService.getBookAccountPrice(id, days);

		return ResponseEntity.ok(price);
	}

	/**
	 * Get pricing for skipper profile
	 *
	 * @param id Skipper id for which to check pricing
	 * @param from Start date
	 * @param to End date
	 * @return The calculated pricing
	 */
	@GetMapping(value = "/price/{id}", params = {"from", "to"})
	public ResponseEntity<Long> get(
			@PathVariable("id") Long id,
			@RequestParam("from")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate from,
			@RequestParam("to")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate to
	) {

		List<LocalDate> days = DateUtils.getDateRange(from, to);
		Long price = accountService.getBookAccountPrice(id, days);

		return ResponseEntity.ok(price);
	}
}
