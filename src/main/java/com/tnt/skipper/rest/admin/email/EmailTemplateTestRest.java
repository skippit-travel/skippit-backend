package com.tnt.skipper.rest.admin.email;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.email.EmailTemplateTestDto;
import com.tnt.skipper.model.email.EmailTemplate;
import com.tnt.skipper.service.email.EmailService;
import com.tnt.skipper.service.email.EmailTemplateService;
import com.tnt.skipper.transform.email.TransformEmailTemplateTest;
import com.tnt.skipper.utils.RestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/email/templates/test")
public class EmailTemplateTestRest {

	@Value("${skippit.email.noreply}")
	private String noreply;

	private final EmailService emailService;
	private final EmailTemplateService emailTemplateService;

	/**
	 * Constructor
	 *
	 * @param emailService EmailService
	 * @param emailTemplateService EmailTemplateService
	 */
	@Autowired
	public EmailTemplateTestRest(EmailService emailService, EmailTemplateService emailTemplateService) {
		this.emailService = emailService;
		this.emailTemplateService = emailTemplateService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @param id Email template id for which to save a test
	 * @param dto Email template test to be saved
	 * @return The save response
	 */
	@PutMapping("/{id}")
	public ResponseEntity<EmailTemplate> put(@CurrentUser AuthUser user, @PathVariable Long id, @RequestBody EmailTemplateTestDto dto) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(new EmailTemplate());
		}

		if ( id == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(new EmailTemplate());
		}

		EmailTemplate template = emailTemplateService.findOne(id);
		if ( template == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(new EmailTemplate());
		}

		template.setTest(TransformEmailTemplateTest.fromDto(dto));
		template = emailTemplateService.save(template);
		return ResponseEntity.ok(template);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param id The email template id for which to send test email
	 * @param dto Email template test to be send
	 * @return The test send response
	 */
	@PostMapping("/{id}")
	public ResponseEntity<Object> post(
			@CurrentUser AuthUser user,
			@PathVariable Long id,
			@RequestBody @Valid EmailTemplateTestDto dto
	) {

		if ( !RestUtils.isAdmin(user) ) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(new EmailTemplate());
		}

		if ( id == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(new EmailTemplate());
		}

		EmailTemplate template = emailTemplateService.findOne(id);
		if ( template == null ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body(new EmailTemplate());
		}

		Map<String, Object> params = new HashMap<>();
		for ( JsonNode param : dto.getParams() ) {
			String paramKey = param.get("key").asText();

			if ( JsonNodeType.ARRAY.equals(param.get("value").getNodeType()) ) {
				List<String> paramValue = StreamSupport
						.stream(param.get("value").spliterator(), false)
						.map(JsonNode::asText)
						.collect(Collectors.toList());
				params.put(paramKey, paramValue);
			}
			else {
				String paramValue = param.get("value").asText();
				params.put(paramKey, paramValue);
			}
		}

		emailService.send(
				noreply,
				new String[] { dto.getEmail() },
				template.getSubject(dto.getLocale()),
				template.getBody(dto.getLocale()),
				params
		);

		return ResponseEntity.ok("");
	}
}
