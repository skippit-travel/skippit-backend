package com.skippit.payment;

import com.skippit.common.Status;
import com.skippit.user.User;

public class TransformPayoutOption {
    private TransformPayoutOption() {}

    public static PayoutOption fromDto(PayoutOptionDto dto, User user) {
        return PayoutOption.builder()
                .type(dto.type())
                .status(Status.ACTIVE)
                .holderName(dto.holderName().strip())
                .bankName(dto.bankName().strip())
                .swift(dto.swift().strip())
                .iban(dto.iban().strip())
                .user(user)
                .build();
    }
}
