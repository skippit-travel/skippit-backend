package com.skippit.listing;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.PhoneResponse;
import com.skippit.common.Status;
import com.skippit.skipper.CrewType;
import com.skippit.skipper.Skipper;
import com.skippit.skipper.SkipperStep;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SkipperListingSummaryResponse(
        @NotNull Long id,
        @NotNull Status status,
        SkipperStep step,
        List<CrewType> types,
        String email,
        @NotNull String name,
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
