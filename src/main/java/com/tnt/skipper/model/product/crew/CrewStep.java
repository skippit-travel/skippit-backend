package com.tnt.skipper.model.product.crew;

import lombok.Getter;

@Getter
public enum CrewStep {
    STEP_0(0),
    STEP_1(1),
    STEP_2(2),
    STEP_3(3),
    STEP_4(4);

    private final int order;

    CrewStep(int order) {
        this.order = order;
    }
}
