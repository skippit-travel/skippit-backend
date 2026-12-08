package com.skippit.payment;

import com.skippit.common.BaseModelDto;
import com.skippit.common.IbanValidation;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class PayoutOptionDto extends BaseModelDto {
    @NotNull
    private PayoutType type;

    @NotEmpty
    private String holderName;

    @NotEmpty
    private String bankName;

    @NotEmpty
    private String swift;

    @NotEmpty
    @IbanValidation
    private String iban;
}
