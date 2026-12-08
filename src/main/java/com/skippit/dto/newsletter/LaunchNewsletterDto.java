package com.skippit.dto.newsletter;

import com.skippit.model.product.skipper.CrewType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotEmpty;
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
}
