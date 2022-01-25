package com.tnt.skipper.rest.newsletter;

import com.tnt.skipper.dto.interested.InterestedForProductDto;
import com.tnt.skipper.model.newsletter.Newsletter;
import com.tnt.skipper.service.newsletter.NewsletterService;
import com.tnt.skipper.transform.TransformInterestedForProduct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/newsletter")
public class NewsletterRest {
	private final Logger logger = LoggerFactory.getLogger(NewsletterRest.class);

	private final NewsletterService newsletterService;

	/**
	 * Constructor
	 *
	 * @param newsletterService InterestedForProductService
	 */
	public NewsletterRest(NewsletterService newsletterService) {
		this.newsletterService = newsletterService;
	}

	@GetMapping
	public ResponseEntity<Object> get() {
		List<Newsletter> interested = newsletterService.findAll();
		return ResponseEntity.ok(interested);
	}

	@PostMapping
	public ResponseEntity<Object> submitForReview(@RequestBody @Valid InterestedForProductDto dto) {
		logger.info("Add email in interested for product: {}", dto.getEmail());

		Newsletter newsletter = TransformInterestedForProduct.fromDto(dto);
		if (newsletterService.findOneByEmail(newsletter.getEmail()) != null) {
			return ResponseEntity
					.status(HttpStatus.CONFLICT)
					.build();
		}

		newsletter = newsletterService.save(newsletter);
		return ResponseEntity.ok(newsletter.getId());
	}
}
