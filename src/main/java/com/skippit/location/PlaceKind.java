package com.skippit.location;

import java.util.Set;

public enum PlaceKind {
    COUNTRY,
    REGION,
    DESTINATION,
    DEPARTURE_POINT;

    public Set<PlaceKind> allowedParents() {
        return switch (this) {
            case COUNTRY -> Set.of();
            case REGION -> Set.of(COUNTRY);
            case DESTINATION -> Set.of(REGION);
            case DEPARTURE_POINT -> Set.of(REGION, DESTINATION);
        };
    }
}
