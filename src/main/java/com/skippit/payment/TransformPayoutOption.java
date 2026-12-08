package com.skippit.payment;

import com.skippit.common.Status;
import com.skippit.user.User;

public class TransformPayoutOption {
    private TransformPayoutOption() {}

    public static PayoutOption fromDto(PayoutOptionDto dto, User user) {
        return PayoutOption.builder()
                .type(dto.getType())
                .status(Status.ACTIVE)
                .holderName(dto.getHolderName().strip())
                .bankName(dto.getBankName().strip())
                .swift(dto.getSwift().strip())
                .iban(dto.getIban().strip())
                .user(user)
                .build();
    }
}
