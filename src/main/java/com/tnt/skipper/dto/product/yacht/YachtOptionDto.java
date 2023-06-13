package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
public class YachtOptionDto extends BaseModelDto {
    private String label;
    private String amount;
    private String priceMeasure;
//    private String code;
//    private String label;
//    private Integer eurocents;
//    private String priceUnit;
}
