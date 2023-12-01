package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.model.product.yacht.OptionType;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder(toBuilder = true)
public class YachtOptionDto implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private Long id;
    private OptionType type;
    private String label;
    private String amount;
    private String priceMeasure;
    private Boolean obligatory;
//    private String code;
//    private String label;
//    private Integer eurocents;
//    private String priceUnit;
}
