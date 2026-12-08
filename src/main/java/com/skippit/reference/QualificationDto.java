package com.skippit.reference;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.BaseModelDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class QualificationDto extends BaseModelDto {
    private String title;
    private String country;
    private QualificationType type;
}
