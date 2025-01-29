package com.skippit.dto.location;

import com.skippit.dto.base.BaseModelDto;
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
    private String code;
    private String name;
    private Float latitude;
    private Float longitude;
    private RegionDto region;
}
