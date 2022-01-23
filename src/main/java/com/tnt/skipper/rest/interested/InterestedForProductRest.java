package com.tnt.skipper.rest.interested;

import com.tnt.skipper.dto.interested.InterestedForProductDto;
import com.tnt.skipper.model.interested.InterestedForProduct;
import com.tnt.skipper.service.interested.InterestedForProductService;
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
@RequestMapping(value = "${skippit.rest.api-url}/interested")
public class InterestedForProductRest {
	private final Logger logger = LoggerFactory.getLogger(InterestedForProductRest.class);

	private final InterestedForProductService interestedService;

	/**
	 * Constructor
	 *
	 * @param interestedService InterestedForProductService
	 */
	public InterestedForProductRest(InterestedForProductService interestedService) {
		this.interestedService = interestedService;
	}

	@GetMapping
	public ResponseEntity<Object> get() {
		List<InterestedForProduct> interested = interestedService.findAll();
		return ResponseEntity.ok(interested);
	}

	@PostMapping
	public ResponseEntity<Object> submitForReview(@RequestBody @Valid InterestedForProductDto dto) {
		logger.info("Add email in interested for product: {}", dto.getEmail());

		InterestedForProduct interested = TransformInterestedForProduct.fromDto(dto);
		if (interestedService.findOneByEmail(interested.getEmail()) != null) {
			return ResponseEntity
					.status(HttpStatus.CONFLICT)
					.build();
		}

		interested = interestedService.save(interested);
		return ResponseEntity.ok(interested.getId());
	}
}
