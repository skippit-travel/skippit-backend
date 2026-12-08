package com.skippit.payment;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import com.skippit.security.model.AuthUser;
import com.skippit.user.TransformUser;
import com.skippit.user.User;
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
