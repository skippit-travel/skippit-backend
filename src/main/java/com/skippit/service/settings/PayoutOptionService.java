package com.skippit.service.settings;

import com.skippit.dto.payments.PayoutOptionDto;
import com.skippit.dto.payments.PayoutOptionResponse;
import com.skippit.model.base.Status;
import com.skippit.model.settings.PayoutOption;
import com.skippit.model.user.User;
import com.skippit.repository.settings.PayoutOptionRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.transform.settings.TransformPayoutOption;
import com.skippit.transform.TransformUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.StreamSupport;

@Service
public class PayoutOptionService extends AbstractService<PayoutOption, PayoutOptionRepository> {
    public PayoutOptionService(PayoutOptionRepository repo) {
        super(repo);
    }

    public List<PayoutOption> findAllByUserId(Long id) {
        return StreamSupport.stream(repo.findAllByUserIdAndStatus(id, Status.ACTIVE).spliterator(), false)
                .toList();
    }

    public PayoutOptionResponse createPayout(AuthUser authUser, PayoutOptionDto dto) {
        User user = TransformUser.authToUser(authUser);
        PayoutOption payout = TransformPayoutOption.fromDto(dto, user);
        payout = repo.save(payout);
        return PayoutOptionResponse.from(payout);
    }

    public void deleteForUser(Long id, Long userId) {
        PayoutOption payout = repo.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        softDelete(payout.getId());
    }
}
