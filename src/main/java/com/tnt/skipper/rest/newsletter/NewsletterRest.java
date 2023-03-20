package com.tnt.skipper.rest.newsletter;

import com.tnt.skipper.dto.newsletter.LaunchNewsletterDto;
import com.tnt.skipper.dto.newsletter.NewsletterDto;
import com.tnt.skipper.model.newsletter.Newsletter;
import com.tnt.skipper.model.newsletter.NewsletterType;
import com.tnt.skipper.service.email.EmailFacade;
import com.tnt.skipper.service.newsletter.NewsletterService;
import com.tnt.skipper.transform.TransformNewsletter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/newsletter")
public class NewsletterRest {
	private final Logger logger = LoggerFactory.getLogger(NewsletterRest.class);

	private final EmailFacade emailFacade;
	private final NewsletterService newsletterService;

	/**
	 * Constructor
	 *
	 * @param emailFacade EmailFacade
	 * @param newsletterService InterestedForProductService
	 */
	@Autowired
	public NewsletterRest(EmailFacade emailFacade, NewsletterService newsletterService) {
		this.emailFacade = emailFacade;
		this.newsletterService = newsletterService;
	}

	@GetMapping
	public ResponseEntity<List<NewsletterDto>> get() {
		List<NewsletterDto> newsletters = newsletterService.findAll()
				.stream()
				.map(TransformNewsletter::toDtoAdmin)
				.collect(Collectors.toList());
		return ResponseEntity.ok(newsletters);
	}

	@PostMapping
	public ResponseEntity<Long> launchNewsletter(@RequestBody @Valid LaunchNewsletterDto dto) {
		logger.info("Subscribe to launch newsletter: {}", dto.getEmail());

		Newsletter newsletter = TransformNewsletter.fromDto(dto);
		newsletter.setType(NewsletterType.LAUNCH);
		if (newsletterService.findOneByEmail(newsletter.getEmail()) != null) {
			return ResponseEntity
					.status(HttpStatus.CONFLICT)
					.build();
		}

		newsletter = newsletterService.save(newsletter);

		emailFacade.sendNewsletterSubscribe(newsletter.getEmail(), newsletter.getUnsubscribeToken());

		return ResponseEntity.ok(newsletter.getId());
	}

	@DeleteMapping
	public ResponseEntity<Object> unsubscribe(@RequestParam String token) {
		Optional<Newsletter> newsletterOptional = newsletterService.findOneByUnsubscribeToken(token);

		newsletterOptional
			.ifPresent(newsletter -> {
				logger.info("Unsubscribe from newsletter: {}", newsletter.getEmail());

				newsletterService.deleteByUnsubscribeToken(newsletter.getUnsubscribeToken());
				emailFacade.sendNewsletterUnsubscribe(newsletter.getEmail());
			});

		if (newsletterOptional.isPresent()) {
			return ResponseEntity.ok().build();
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
	}
}
