package com.skippit.transform.settings;

import com.skippit.dto.payments.PayoutOptionDto;
import com.skippit.model.base.Status;
import com.skippit.model.settings.PayoutOption;
import com.skippit.model.user.User;

public class TransformPayoutOption {
    private TransformPayoutOption() {}

    public static PayoutOptionDto toDto(PayoutOption entity) {
        return PayoutOptionDto.builder()
                .id(entity.getId())
                .type(entity.getType())
                .holderName(entity.getHolderName())
                .bankName(entity.getBankName())
                .swift(entity.getSwift())
                .iban(entity.getIban())
                .build();
    }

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
