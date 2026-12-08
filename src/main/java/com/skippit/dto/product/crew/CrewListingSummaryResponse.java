package com.skippit.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.base.Status;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.CrewStep;
import com.skippit.model.product.crew.CrewType;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CrewListingSummaryResponse(
        Long id,
        Status status,
        CrewStep step,
        List<CrewType> types,
        String email,
        String name,
        String bio,
        PhoneResponse phone,
        LocalDate birthday
) {
    public static CrewListingSummaryResponse from(Crew crew) {
        var user = crew.getUser();
        return new CrewListingSummaryResponse(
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
