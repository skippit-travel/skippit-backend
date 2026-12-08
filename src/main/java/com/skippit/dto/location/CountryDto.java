package com.skippit.dto.location;

import com.skippit.dto.base.BaseModelDto;
import jakarta.validation.constraints.NotBlank;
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
public class CountryDto extends BaseModelDto {
    @NotBlank(message = "country.iso.null")
    private String iso;
    private String code;
    private String name;
}
