package com.skippit.company;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CompanyUpdateDto extends CompanyCreateDto {
    private Long id;
}
