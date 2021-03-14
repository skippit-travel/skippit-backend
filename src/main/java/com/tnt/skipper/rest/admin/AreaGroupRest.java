package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.service.area.AreaGroupService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.transform.TransformAreaGroup;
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
@RequestMapping(value = "${skippit.rest.api-url}/admin/area-groups")
public class AreaGroupRest {
	private final Logger logger = LoggerFactory.getLogger(AreaGroupRest.class);

	private final AreaGroupService areaGroupService;
	private final ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param areaGroupService AreaGroupService
	 * @param errorMessageService ErrorMessageService
	 */
	public AreaGroupRest(AreaGroupService areaGroupService, ErrorMessageService errorMessageService) {
		this.areaGroupService = areaGroupService;
		this.errorMessageService = errorMessageService;
	}

	/**
	 * Get all the AreaGroups from database
	 *
	 * @return The list of AreaGroups
	 */
	@GetMapping
	public ResponseEntity<List<AreaGroupDto>> get() {
		List<AreaGroupDto> areaGroups = areaGroupService
				.findAll()
				.stream()
				.map(TransformAreaGroup::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(areaGroups);
	}

	/**
	 * Save AreaGroups
	 *
	 * @param user Logged in user
	 * @param dtos The list of AreaGroups to save
	 * @return Get all the AreaGroups after the save
	 */
	@PutMapping
	public ResponseEntity<Object> put(@CurrentUser AuthUser user, @RequestBody List<AreaGroupDto> dtos) {
		logger.info("Admin: Saving AreaGroups");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action put AreaGroups");
			ErrorDto error = errorMessageService.getError("error.forbidden");
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(error);
		}

		if ( ListUtils.isEmpty(dtos) ) {
			return ResponseEntity.ok(Collections.emptyList());
		}

		// Save the area groups
		List<AreaGroup> toBeSaved = dtos
				.stream()
				.map(TransformAreaGroup::fromDtoAdmin)
				.collect(Collectors.toList());
		areaGroupService.save(toBeSaved);

		// Prepare and send the response
		List<AreaGroupDto> saved = areaGroupService
				.findAll()
				.stream()
				.map(TransformAreaGroup::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(saved);
	}

	/**
	 *
	 * @param id The AreaGroup id to be deleted
	 * @return The delete response
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		areaGroupService.delete(id);
		return ResponseEntity.ok("");
	}
}
