package com.tnt.skipper.rest.search;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.search.Filters;
import com.tnt.skipper.model.account.business.Account;
import com.tnt.skipper.service.account.business.AccountService;
import com.tnt.skipper.transform.TransformBusinessAccount;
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

	private AccountService accountService;

	/**
	 * Constructor
	 *
	 * @param accountService
	 */
	@Autowired
	public SearchBusinessAccountRest(AccountService accountService) {
		this.accountService = accountService;
	}

	/**
	 *
	 * @param filters
	 * @param page
	 * @param size
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> search(
			Filters filters,
			@RequestParam(name = "page", required = false) Integer page,
			@RequestParam(name = "size", required = false) Integer size) {
		Page<BusinessAccountDto> accounts = accountService.search(filters, page != null ? page : 0, size != null ? size : 6);
		return ResponseEntity.ok(accounts);
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	@GetMapping(value = "/{id}")
	public ResponseEntity<?> get(@PathVariable Long id) {
		Account account = accountService.getActiveById(id);
		if ( account == null ) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(HttpStatus.NOT_FOUND);
		return ResponseEntity.ok(TransformBusinessAccount.toDto(account));
	}

	/**
	 *
	 * @param id
	 * @param daysCount
	 * @param date
	 * @return
	 */
	@GetMapping(value = "/price/{id}", params = {"days", "date"})
	public ResponseEntity<?> get(
			@PathVariable("id") Long id,
			@RequestParam("days") Integer daysCount,
			@RequestParam("date")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate date) {

		LocalDate stop = date.plusDays(daysCount - 1);
		List<LocalDate> days = DateUtils.getDateRange(date, stop);

		Long price = accountService.getBookAccountPrice(id, days);

		return ResponseEntity.ok(price);
	}

	/**
	 *
	 * @param id
	 * @param from
	 * @param to
	 * @return
	 */
	@GetMapping(value = "/price/{id}", params = {"from", "to"})
	public ResponseEntity<?> get(
			@PathVariable("id") Long id,
			@RequestParam("from")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate from,
			@RequestParam("to")
			@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
			LocalDate to) {

		List<LocalDate> days = DateUtils.getDateRange(from, to);
		Long price = accountService.getBookAccountPrice(id, days);

		return ResponseEntity.ok(price);
	}
}
