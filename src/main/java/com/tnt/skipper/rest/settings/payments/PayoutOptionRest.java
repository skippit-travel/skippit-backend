package com.tnt.skipper.rest.settings.payments;

import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.dto.payments.PayoutOptionDto;
import com.tnt.skipper.service.payments.PayoutOptionService;
import com.tnt.skipper.transform.TransformPayoutOption;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/settings/payments/payouts")
public class PayoutOptionRest {

	public final PayoutOptionService payoutOptionService;

	@Autowired
	public PayoutOptionRest(PayoutOptionService payoutOptionService) {
		this.payoutOptionService = payoutOptionService;
	}

	@GetMapping
	public ResponseEntity<List<PayoutOptionDto>> get(@CurrentUser AuthUser user) {
		List<PayoutOptionDto> dtos = payoutOptionService.findAllByUserId(user.getId())
				.stream()
				.map(TransformPayoutOption::toDto)
                .toList();

		return ResponseEntity.ok(dtos);
	}

	@PostMapping
	public ResponseEntity<PayoutOptionDto> post(@CurrentUser AuthUser user, @RequestBody @Validated PayoutOptionDto dto) {
		PayoutOptionDto payout = payoutOptionService.createPayout(user, dto);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(payout);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Serializable> delete(@PathVariable Long id) {
		payoutOptionService.delete(id);
		return ResponseEntity.ok("");
	}
}
