package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.model.product.yacht.PriceMeasure;
import com.tnt.skipper.nausys.dto.NAUSYS_RestPriceMeasure;

public class TransformPriceMeasure {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformPriceMeasure() {}

    public static PriceMeasure get(Long id) {
        return PriceMeasure.builder()
                .nausysId(id)
                .build();
    }

    public static PriceMeasure fromNausys(NAUSYS_RestPriceMeasure dto) {
        return PriceMeasure.builder()
                .nausysId(dto.getId())
                .name(TransformTranslation.fromNausys(dto.getName()))
                .build();
    }
}
