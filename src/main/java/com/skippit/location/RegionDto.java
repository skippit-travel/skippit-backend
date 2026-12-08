package com.skippit.location;

import com.skippit.common.BaseModelDto;
import com.skippit.common.HasId;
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
public class RegionDto extends BaseModelDto {
    private String code;
    private String name;
    @HasId(message = "region.country.id.null")
    private CountryDto country;
}
