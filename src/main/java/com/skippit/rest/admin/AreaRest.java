package com.skippit.rest.admin;

import com.skippit.dto.area.AreaDto;
import com.skippit.model.area.Area;
import com.skippit.service.area.AreaService;
import com.skippit.transform.area.TransformArea;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/areas")
public class AreaRest {
	private final Logger logger = LoggerFactory.getLogger(AreaRest.class);

	private final AreaService areaService;

	/**
	 * Constructor
	 *
	 * @param areaService AreaService
	 */
	public AreaRest(AreaService areaService) {
		this.areaService = areaService;
	}

	/**
	 * Get all Areas from database
	 *
	 * @return List of all Areas
	 */
	@GetMapping
	public ResponseEntity<List<AreaDto>> get() {
		List<AreaDto> areas = areaService
				.findAll()
				.stream()
				.map(TransformArea::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(areas);
	}

	/**
	 * Save a list of Areas
	 *
	 * @param dtos List of all Areas after the save
	 * @return
	 */
	@PutMapping
	public ResponseEntity<Object> put(@RequestBody List<AreaDto> dtos) {
		logger.info("Admin: Saving Areas");

		// Save the areas
		if ( !ListUtils.isEmpty(dtos) ) {
			List<Area> toBeSaved = dtos.stream()
					.map(TransformArea::fromDtoAdmin)
					.collect(Collectors.toList());
			areaService.save(toBeSaved);
		}

		// Prepare and send the response
		List<AreaDto> saved = areaService
				.findAll()
				.stream()
				.map(TransformArea::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(saved);
	}

	/**
	 *
	 * @param id ID of area to delete
	 * @return Delete response
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		areaService.delete(id);
		return ResponseEntity.ok("");
	}
}
