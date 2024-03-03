package com.tnt.skipper.dto.availability;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AvailabilityDateDto extends BaseModelDto {

    @NotNull(message = "error.availability.date.null")
    private LocalDate date;

    @NotNull(message = "error.availability.amount.null")
    private Integer amount;

    private Integer discount;
    private Integer amountFinal;
}
