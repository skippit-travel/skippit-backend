package com.skippit.newsletter;

import com.skippit.skipper.CrewType;
import com.skippit.user.LocaleDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LaunchNewsletterDto {
    @NotEmpty
    private String email;

    @NotEmpty
    private List<CrewType> crewTypes;

    @Pattern(regexp = LocaleDto.SUPPORTED)
    private String locale;
}
