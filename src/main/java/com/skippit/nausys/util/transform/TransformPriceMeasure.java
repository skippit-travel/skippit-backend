package com.skippit.nausys.util.transform;

import com.skippit.model.product.yacht.PriceMeasure;
import com.skippit.nausys.dto.NAUSYS_RestPriceMeasure;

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
