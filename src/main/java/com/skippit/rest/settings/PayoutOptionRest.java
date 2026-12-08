package com.skippit.rest.settings;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.payments.PayoutOptionDto;
import com.skippit.service.settings.PayoutOptionService;
import com.skippit.transform.settings.TransformPayoutOption;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;

@RestController
@RequestMapping(value = "/api/settings/payouts")
public class PayoutOptionRest {
    public final PayoutOptionService payoutOptionService;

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
