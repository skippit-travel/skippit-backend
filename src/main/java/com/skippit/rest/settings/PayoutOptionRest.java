package com.skippit.rest.settings;

import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.payments.PayoutOptionDto;
import com.skippit.dto.payments.PayoutOptionResponse;
import com.skippit.service.settings.PayoutOptionService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/settings/payouts")
public class PayoutOptionRest {
    public final PayoutOptionService payoutOptionService;

    public PayoutOptionRest(PayoutOptionService payoutOptionService) {
        this.payoutOptionService = payoutOptionService;
    }

    @GetMapping
    public List<PayoutOptionResponse> get(@CurrentUser AuthUser user) {
        return payoutOptionService.findAllByUserId(user.getId())
                .stream()
                .map(PayoutOptionResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayoutOptionResponse post(@CurrentUser AuthUser user, @RequestBody @Validated PayoutOptionDto dto) {
        return payoutOptionService.createPayout(user, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@CurrentUser AuthUser user, @PathVariable Long id) {
        payoutOptionService.deleteForUser(id, user.getId());
    }
}
