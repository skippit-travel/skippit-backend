package com.tnt.skipper.dto.payments;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.payments.PayoutType;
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
	private PayoutType type;
	private String holderName;
	private String bankName;
	private String swift;
	private String iban;
}
