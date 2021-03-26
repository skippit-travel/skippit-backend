package com.tnt.skipper.rest.admin.email;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.email.EmailTemplateDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.email.EmailTemplate;
import com.tnt.skipper.service.email.EmailTemplateService;
import com.tnt.skipper.transform.email.TransformEmailTemplate;
import com.tnt.skipper.utils.RestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/email/templates")
public class EmailTemplateRest {

	private final EmailTemplateService emailTemplateService;

	/**
	 * Constructor
	 *
	 * @param emailTemplateService EmailTemplateService
	 */
	@Autowired
	public EmailTemplateRest(EmailTemplateService emailTemplateService) {
		this.emailTemplateService = emailTemplateService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @return List of email templates
	 */
	@GetMapping
	public ResponseEntity<List<EmailTemplateDto>> get(@CurrentUser AuthUser user) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(Collections.emptyList());
		}

		List<EmailTemplateDto> dtos = emailTemplateService
				.findAllByStatus(Status.ACTIVE)
				.stream()
				.map(TransformEmailTemplate::toDto)
				.collect(Collectors.toList());

		return ResponseEntity.ok(dtos);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param id The id of the email template to fetch
	 * @return The found email template
	 */
	@GetMapping("/{id}")
	public ResponseEntity<EmailTemplateDto> get(@CurrentUser AuthUser user, @PathVariable Long id) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(new EmailTemplateDto());
		}

		if ( id == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(new EmailTemplateDto());
		}

		EmailTemplate template = emailTemplateService.findOne(id);
		if ( template == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(new EmailTemplateDto());
		}

		EmailTemplateDto dto = TransformEmailTemplate.toDto(template);
		return ResponseEntity.ok(dto);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param dto EmailTemplateDto to be created
	 * @return The create response
	 */
	@PostMapping
	public ResponseEntity<EmailTemplateDto> post(@CurrentUser AuthUser user, @RequestBody @Valid EmailTemplateDto dto) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(new EmailTemplateDto());
		}

		// When creating new template, if there is already on with the same event, then it's a conflict
		if ( dto.getId() == null ) {
			EmailTemplate conflictTemplate = emailTemplateService.findOneByEvent(dto.getEvent());
			if ( conflictTemplate != null ) {
				return ResponseEntity
						.status(HttpStatus.CONFLICT)
						.body(new EmailTemplateDto());
			}
		}

		EmailTemplate template = TransformEmailTemplate.fromDto(dto);
		template = emailTemplateService.save(template);
		return ResponseEntity.ok(TransformEmailTemplate.toDto(template));
	}


	/**
	 *
	 * @param user Logged in user
	 * @param id Email template id to delete
	 * @return The delete response
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<Serializable> delete(@CurrentUser AuthUser user, @PathVariable Long id) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body("");
		}

		emailTemplateService.delete(id);
		return ResponseEntity.ok("");
	}
}
