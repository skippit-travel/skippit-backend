package com.tnt.skipper.rest.admin.email;

import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.model.email.EmailTemplate;
import com.tnt.skipper.service.email.EmailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.admin-url}/email/events")
public class EmailEventRest {

	private final EmailTemplateService emailTemplateService;

	/**
	 * Constructor
	 *
	 * @param emailTemplateService EmailTemplateService
	 */
	@Autowired
	public EmailEventRest(EmailTemplateService emailTemplateService) {
		this.emailTemplateService = emailTemplateService;
	}

	/**
	 * Get available EmailEvents
	 *
	 * @param filter If set to "nonset" will only return the list of non set email events, else will return all
	 * @return List of email events
	 */
	@GetMapping
	public ResponseEntity<Object> get(@RequestParam(required = false) String filter) {

		List<EmailEvent> events;
		List<EmailEvent> eventsAll = Arrays.asList(EmailEvent.values());

		if ( "nonset".equals(filter) ) {
			List<EmailEvent> eventsInDb = emailTemplateService
					.findAll()
					.stream()
					.map(EmailTemplate::getEvent)
					.collect(Collectors.toList());

			events = eventsAll
					.stream()
					.filter(event -> !eventsInDb.contains(event))
					.collect(Collectors.toList());
		}
		else {
			events = eventsAll;
		}

		return ResponseEntity.ok(events);
	}
}
