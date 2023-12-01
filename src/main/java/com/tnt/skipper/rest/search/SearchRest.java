package com.tnt.skipper.rest.search;

import com.tnt.skipper.dto.product.crew.CrewTeaserDto;
import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.dto.product.yacht.YachtTeaserDto;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.product.yacht.YachtService;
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

	private final CrewService crewService;
    private final YachtService yachtService;

	/**
	 * Constructor
	 *
	 * @param crewService CrewService
     * @param yachtService YachtService
     */
	@Autowired
	public SearchRest(CrewService crewService, YachtService yachtService) {
		this.crewService = crewService;
        this.yachtService = yachtService;
	}

	/**
	 * Search skipper profiles
	 *
	 * @param searchFilters Search filters
	 * @param pageFilters Page filters
	 * @return The list of found profiles
	 */
	@GetMapping("/crew")
	public ResponseEntity<Page<CrewTeaserDto>> searchProfiles(
			SearchFilters searchFilters,
			PageFilters pageFilters,
			@RequestParam(defaultValue = "insertedAt:ASC") String[] sort
	) {
		Page<CrewTeaserDto> crews = crewService.search(searchFilters, pageFilters, sort);
		return ResponseEntity.ok(crews);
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
