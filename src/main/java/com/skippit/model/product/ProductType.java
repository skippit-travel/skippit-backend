package com.skippit.model.product;

import lombok.Getter;

/**
 * @author TnT
 */
@Getter
public enum ProductType {
    CREW,
    YACHT,
	SKIPPER;

    public static final String CREW_DISCRIMINATOR = "CREW";
    public static final String YACHT_DISCRIMINATOR = "YACHT";
    public static final String SKIPPER_DISCRIMINATOR = "SKIPPER";
}
