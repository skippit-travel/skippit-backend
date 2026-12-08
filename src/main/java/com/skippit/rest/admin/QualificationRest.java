package com.skippit.rest.admin;

import com.skippit.dto.qualification.QualificationDto;
import com.skippit.model.qualification.Qualification;
import com.skippit.service.qualification.QualificationService;
import com.skippit.transform.product.crew.TransformQualification;
import com.skippit.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/admin/qualifications")
public class QualificationRest {
	private final Logger logger = LoggerFactory.getLogger(QualificationRest.class);

	private final QualificationService qualificationService;

	/**
	 * Constructor
	 *
	 * @param qualificationService QualificationService
	 */
	@Autowired
	public QualificationRest(QualificationService qualificationService) {
		this.qualificationService = qualificationService;
	}

	/**
	 *
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<Object> get() {
		logger.info("Admin: Fetching all licences");

		List<QualificationDto> qualifications = qualificationService.findAll()
				.stream()
				.map(TransformQualification::toDtoAdmin)
				.collect(Collectors.toList());

		return ResponseEntity.ok(qualifications);
	}

	/**
	 *
	 * @param dtos Licences to be saved
	 * @return The response
	 */
	@PutMapping
	public ResponseEntity<Object> put(@RequestBody List<QualificationDto> dtos) {
		logger.info("Admin: Saving licences");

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