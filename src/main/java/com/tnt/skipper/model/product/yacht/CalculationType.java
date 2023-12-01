package com.tnt.skipper.model.product.yacht;

public enum CalculationType {
    SEPARATE_PAYMENT,
    ADVANCE_PAYMENT;

    public static CalculationType fromNausys(String str) {
        if (str == null || str.isEmpty()) return null;
        return CalculationType.valueOf(str);
    }
}
