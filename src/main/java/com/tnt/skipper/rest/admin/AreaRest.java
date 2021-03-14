package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.area.AreaDto;
import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.service.area.AreaService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.transform.TransformArea;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/admin/areas")
public class AreaRest {
	private final Logger logger = LoggerFactory.getLogger(AreaRest.class);

	private final AreaService areaService;
	private final ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param areaService AreaService
	 * @param errorMessageService ErrorMessageService
	 */
	public AreaRest(AreaService areaService, ErrorMessageService errorMessageService) {
		this.areaService = areaService;
		this.errorMessageService = errorMessageService;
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
	 * @param user Logged in user
	 * @param dtos List of all Areas after the save
	 * @return
	 */
	@PutMapping
	public ResponseEntity<Object> put(@CurrentUser AuthUser user, @RequestBody List<AreaDto> dtos) {
		logger.info("Admin: Saving Areas");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post Areas");
			ErrorDto error = errorMessageService.getError("error.forbidden");
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(error);
		}

		if ( ListUtils.isEmpty(dtos) ) {
			return ResponseEntity.ok(Collections.emptyList());
		}

		// Save the areas
		List<Area> toBeSaved = dtos.stream()
				.map(TransformArea::fromDtoAdmin)
				.collect(Collectors.toList());
		areaService.save(toBeSaved);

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
