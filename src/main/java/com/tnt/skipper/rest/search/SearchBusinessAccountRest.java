package com.tnt.skipper.rest.search;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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
	public ResponseEntity<?> search(@RequestParam(name = "page", required = false) Integer page, @RequestParam(name = "size", required = false) Integer size) {
		Page<BusinessAccount> accounts = businessAccountService.getAllActive(page != null ? page : 0, size != null ? size : 5);
		return ResponseEntity.ok(accounts);
	}

	@GetMapping(value = "/{id}")
	public ResponseEntity<?> searchById(@PathVariable Long id) {
		BusinessAccount account = businessAccountService.findOne(id);
		return ResponseEntity.ok(account);
	}
}
