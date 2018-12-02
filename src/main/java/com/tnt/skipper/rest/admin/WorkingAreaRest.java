package com.tnt.skipper.rest.admin;

import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.location.WorkingAreaService;
import com.tnt.skipper.service.message.ErrorMessageService;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/admin/working-areas")
public class WorkingAreaRest {
	private Logger logger = LoggerFactory.getLogger(WorkingAreaRest.class);

	private WorkingAreaService workingAreaService;
	private ErrorMessageService errorMessageService;

	/**
	 * Constructor
	 *
	 * @param workingAreaService
	 * @param errorMessageService
	 */
	@Autowired
	public WorkingAreaRest(WorkingAreaService workingAreaService, ErrorMessageService errorMessageService) {
		this.workingAreaService = workingAreaService;
		this.errorMessageService = errorMessageService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@AuthenticationPrincipal User user) {
		logger.info("Admin: Fetching all working areas");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
		}

		List<WorkingArea> workingAreas = workingAreaService.findAll();
		return new ResponseEntity<>(workingAreas, HttpStatus.OK);
	}

	/**
	 * 
	 * @param user
	 * @param workingAreas
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @RequestBody List<WorkingArea> workingAreas) {
		logger.info("Admin: Creating new working areas");

//		if ( !RestUtils.isAdmin(user) ) {
//			logger.info("Forbidden action post licences");
//			ValidationErrorDto veDto = new ValidationErrorDto(Collections.singletonList(errorMessageService.getError("error.forbidden")));
//			return new ResponseEntity<>(veDto, HttpStatus.FORBIDDEN);
//		}

		if ( ListUtils.isEmpty(workingAreas) ) {
			return new ResponseEntity<>(workingAreas, HttpStatus.OK);
		}

		// Save/Update Licences
		Iterable<WorkingArea> saved = workingAreaService.save(workingAreas);

		// Send the response
		return new ResponseEntity<>(saved, HttpStatus.OK);
	}
}