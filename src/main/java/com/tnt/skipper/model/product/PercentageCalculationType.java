package com.tnt.skipper.model.product;

public enum PercentageCalculationType {
    PRICELIST_PRICE,
    CLIENT_PRICE,
    AGENCY_PRICE;

    public static PercentageCalculationType fromNausys(String str) {
        if (str == null || str.isEmpty()) return null;
        return PercentageCalculationType.valueOf(str);
    }
}
