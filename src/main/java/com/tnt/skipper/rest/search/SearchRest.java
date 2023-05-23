package com.tnt.skipper.rest.search;

import com.tnt.skipper.dto.business.profile.ProfileTeaserDto;
import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.dto.product.yacht.YachtTeaserDto;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.product.YachtService;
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
@RequestMapping(value = "${skippit.rest.api-url}/search")
public class SearchRest {

    private final YachtService yachtService;
	private final AccountService accountService;

	/**
	 * Constructor
	 *
     * @param yachtService YachtService
	 * @param accountService AccountService
     */
	@Autowired
	public SearchRest(YachtService yachtService, AccountService accountService) {
        this.yachtService = yachtService;
		this.accountService = accountService;
	}

	/**
	 * Search skipper profiles
	 *
	 * @param searchFilters Search filters
	 * @param pageFilters Page filters
	 * @return The list of found profiles
	 */
	@GetMapping("/profiles")
	public ResponseEntity<Page<ProfileTeaserDto>> searchProfiles(
			SearchFilters searchFilters,
			PageFilters pageFilters,
			@RequestParam(defaultValue = "insertedAt:ASC") String[] sort
	) {
		Page<ProfileTeaserDto> accounts = accountService.search(searchFilters, pageFilters, sort);
		return ResponseEntity.ok(accounts);
	}

    @GetMapping("/yachts")
    public ResponseEntity<Page<YachtTeaserDto>> searchYachts(
            SearchFilters searchFilters,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        Page<YachtTeaserDto> yachts = yachtService.search(searchFilters, pageFilters, sort);
        return ResponseEntity.ok(yachts);
    }
}
