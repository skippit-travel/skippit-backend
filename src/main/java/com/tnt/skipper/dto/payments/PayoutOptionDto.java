package com.tnt.skipper.dto.payments;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.settings.PayoutType;
import com.tnt.skipper.validation.iban.IbanValidation;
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
