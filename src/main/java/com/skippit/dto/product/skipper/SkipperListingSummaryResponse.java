package com.skippit.dto.product.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.base.Status;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.product.skipper.SkipperStep;
import com.skippit.model.product.skipper.SkipperType;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperListingSummaryResponse(
        Long id,
        Status status,
        SkipperStep step,
        List<SkipperType> types,
        String email,
        String name,
        String bio,
        PhoneResponse phone,
        LocalDate birthday
) {
    public static SkipperListingSummaryResponse from(Skipper skipper) {
        var user = skipper.getUser();
        return new SkipperListingSummaryResponse(
                skipper.getId(),
                skipper.getStatus(),
                skipper.getStep(),
                List.copyOf(skipper.getTypes()),
                user != null ? user.getCredentials().getEmail() : null,
                user != null ? user.getName() : null,
                skipper.getBio(),
                PhoneResponse.from(skipper.getPhone()),
                skipper.getBirthday()
        );
    }
}
