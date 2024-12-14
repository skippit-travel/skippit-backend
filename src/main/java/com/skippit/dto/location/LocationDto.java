package com.skippit.dto.location;

import com.skippit.dto.base.BaseModelDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class LocationDto extends BaseModelDto {
    private String name;
    private Float latitude;
    private Float longitude;

    @Valid
    @NotNull
    private RegionDto region;
}
