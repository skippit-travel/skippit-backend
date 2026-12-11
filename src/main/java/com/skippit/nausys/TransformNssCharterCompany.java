package com.skippit.nausys;

import com.skippit.common.Status;
import com.skippit.nausys.dto.NAUSYS_RestCharterCompany;
import org.springframework.util.StringUtils;

public class TransformNssCharterCompany {
    private TransformNssCharterCompany() {}

    public static NssCharterCompany fromNausys(NAUSYS_RestCharterCompany dto) {
        return NssCharterCompany.builder()
                .status(Status.ACTIVE)
                .nausysId(dto.getId())
                .name(dto.getName())
                .phone(StringUtils.hasText(dto.getPhone()) ? dto.getPhone() : dto.getMobile())
                .email(dto.getEmail())
                .build();
    }
}
