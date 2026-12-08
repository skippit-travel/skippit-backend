package com.skippit.service.settings;

import com.skippit.dto.payments.PayoutOptionDto;
import com.skippit.model.base.Status;
import com.skippit.model.settings.PayoutOption;
import com.skippit.model.user.User;
import com.skippit.repository.settings.PayoutOptionRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.transform.settings.TransformPayoutOption;
import com.skippit.transform.TransformUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.StreamSupport;

@Service
public class PayoutOptionService extends AbstractService<PayoutOption, PayoutOptionRepository> {
    public PayoutOptionService(PayoutOptionRepository repo) {
        super(repo);
    }

    public List<PayoutOption> findAllByUserId(Long id) {
        return StreamSupport.stream(getRepo().findAllByUserIdAndStatus(id, Status.ACTIVE).spliterator(), false)
                .toList();
    }

    public PayoutOptionDto createPayout(AuthUser authUser, PayoutOptionDto dto) {
        User user = TransformUser.authToUser(authUser);
        PayoutOption payout = TransformPayoutOption.fromDto(dto, user);
        payout = getRepo().save(payout);
        return TransformPayoutOption.toDto(payout);
    }
}
