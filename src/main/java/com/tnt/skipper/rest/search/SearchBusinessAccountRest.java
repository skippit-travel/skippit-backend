package com.tnt.skipper.rest.search;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.search.Filters;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/search/business-accounts")
public class SearchBusinessAccountRest {

	private BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param businessAccountService
	 */
	@Autowired
	public SearchBusinessAccountRest(BusinessAccountService businessAccountService) {
		this.businessAccountService = businessAccountService;
	}

	@GetMapping
	public ResponseEntity<?> search(
			Filters filters,
			@RequestParam(name = "page", required = false) Integer page,
			@RequestParam(name = "size", required = false) Integer size) {
		Page<BusinessAccountDto> accounts = businessAccountService.search(filters, page != null ? page : 0, size != null ? size : 6);
		return ResponseEntity.ok(accounts);
	}

	@GetMapping(value = "/{id}")
	public ResponseEntity<?> searchById(@PathVariable Long id) {
		BusinessAccountDto dto = businessAccountService.getActiveDtoById(id);
		return dto != null
				? ResponseEntity.ok(dto)
				: ResponseEntity.status(HttpStatus.NOT_FOUND).body(HttpStatus.NOT_FOUND);
	}
}
