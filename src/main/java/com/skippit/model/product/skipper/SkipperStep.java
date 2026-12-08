package com.skippit.model.product.skipper;

import lombok.Getter;

@Getter
public enum SkipperStep {
    STEP_0(0),
    STEP_1(1),
    STEP_2(2),
    STEP_3(3),
    STEP_4(4);

    private final int order;

    SkipperStep(int order) {
        this.order = order;
    }
}
