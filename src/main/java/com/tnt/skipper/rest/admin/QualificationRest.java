package com.tnt.skipper.rest.admin;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.qualification.QualificationDto;
import com.tnt.skipper.dto.validation.ErrorDto;
import com.tnt.skipper.dto.validation.ValidationErrorDto;
import com.tnt.skipper.model.qualification.Qualification;
import com.tnt.skipper.service.message.ErrorService;
import com.tnt.skipper.service.qualification.QualificationService;
import com.tnt.skipper.transform.TransformQualification;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.RestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/admin/qualifications")
public class QualificationRest {
	private final Logger logger = LoggerFactory.getLogger(QualificationRest.class);

	private final ErrorService errorService;
	private final QualificationService qualificationService;

	/**
	 * Constructor
	 *
	 * @param errorService ErrorMessageService
	 * @param qualificationService QualificationService
	 */
	@Autowired
	public QualificationRest(ErrorService errorService, QualificationService qualificationService) {
		this.errorService = errorService;
		this.qualificationService = qualificationService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get(@CurrentUser AuthUser user) {
		logger.info("Admin: Fetching all licences");

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(new ValidationErrorDto(Collections.singletonList(errorService.getError("error.forbidden"))));
		}

		List<QualificationDto> qualifications = qualificationService.findAll()
				.stream()
				.map(TransformQualification::toDtoAdmin)
				.collect(Collectors.toList());

		return ResponseEntity.ok(qualifications);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param dtos Licences to be saved
	 * @return The response
	 */
	@PutMapping
	public ResponseEntity<Object> put(@CurrentUser AuthUser user, @RequestBody List<QualificationDto> dtos) {
		logger.info("Admin: Saving licences");

		if ( !RestUtils.isAdmin(user) ) {
			logger.info("Forbidden action post licences");
			ErrorDto error = errorService.getError("error.forbidden");
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(error);
		}

		// Save/Update Licences
		if ( !ListUtils.isEmpty(dtos) ) {
			List<Qualification> licences = dtos
					.stream()
					.map(TransformQualification::fromDtoAdmin)
					.collect(Collectors.toList());
			qualificationService.save(licences);
		}

		// Prepare and send the response
		List<QualificationDto> saved = qualificationService
				.findAll()
				.stream()
				.map(TransformQualification::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(saved);
	}

	/**
	 *
	 * @param id ID of licence to delete
	 * @return Delete response
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<String> delete(@PathVariable Long id) {
		qualificationService.delete(id);
		return ResponseEntity.ok("");
	}
}