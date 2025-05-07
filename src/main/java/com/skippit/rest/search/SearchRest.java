package com.skippit.rest.search;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.crew.CrewDto;
import com.skippit.dto.product.yacht.YachtTeaserDto;
import com.skippit.service.product.crew.CrewService;
import com.skippit.service.product.yacht.YachtService;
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
	public ResponseEntity<Page<CrewDto>> searchProfiles(
			SearchFilters searchFilters,
			PageFilters pageFilters,
			@RequestParam(defaultValue = "insertedAt:ASC") String[] sort
	) {
		Page<CrewDto> crews = crewService.search(searchFilters, pageFilters, sort);
//		Page<CrewDto> crews = crewService.searchOld(searchFilters, pageFilters, sort);
		return ResponseEntity.ok(crews);
	}

    /**
     * Searches for yachts based on the provided search filters and pagination parameters.
     *
     * @param searchFilters SearchFilters - the criteria used to filter the yachts
     * @param pageFilters PageFilters - the pagination parameters including page number and size
     * @param sort String[] - the sorting criteria in the format "field:direction"
     * @return Page<YachtTeaserDto>
     */
    @GetMapping("/yachts")
    public ResponseEntity<Page<YachtTeaserDto>> searchYachts(
            SearchFilters searchFilters,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "insertedAt:ASC") String[] sort
    ) {
        Page<YachtTeaserDto> yachts = yachtService.search(searchFilters, pageFilters, sort);
//        Page<YachtTeaserDto> yachts = yachtService.searchOld(searchFilters, pageFilters, sort);
        return ResponseEntity.ok(yachts);
    }
}
