package com.skippit.dto.payments;

import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.settings.PayoutType;
import com.skippit.validation.constraints.IbanValidation;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
