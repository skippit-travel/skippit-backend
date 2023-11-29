package com.tnt.skipper.dto.settings;

import com.tnt.skipper.dto.base.BaseModelDto;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class CompanyDetailsDto extends BaseModelDto {

    @NotEmpty(message = "name.empty")
    private String name;

    @NotEmpty(message = "address.empty")
    private String address;

    @NotEmpty(message = "vat.empty")
    private String vat;
}
