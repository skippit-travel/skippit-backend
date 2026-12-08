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
    public static SkipperListingSummaryResponse from(Skipper crew) {
        var user = crew.getUser();
        return new SkipperListingSummaryResponse(
                crew.getId(),
                crew.getStatus(),
                crew.getStep(),
                List.copyOf(crew.getTypes()),
                user != null ? user.getCredentials().getEmail() : null,
                user != null ? user.getName() : null,
                crew.getBio(),
                PhoneResponse.from(crew.getPhone()),
                crew.getBirthday()
        );
    }
}
