package com.skippit.availability;

import com.skippit.common.Status;
import com.skippit.product.Product;
import com.skippit.skipper.Skipper;

import java.util.HashSet;

public class TransformAvailability {
    private TransformAvailability() {}

    public static Availability get(Long id, Product product) {
        return Availability.builder()
                .id(id)
                .status(Status.AVAILABLE)
                .product(product)
                .requireApproval(true)
                .dates(new HashSet<>())
                .build();
    }

    public static Availability get(Skipper skipper) {
        return Availability.builder()
                .status(Status.AVAILABLE)
                .product(skipper)
                .requireApproval(true)
                .dates(new HashSet<>())
                .build();
    }

    public static void copyOptionsFromDto(Availability availability, AvailabilityDto dto) {
        availability.setMinDays(dto.getMinDays());
        availability.setMaxDays(dto.getMaxDays());
        availability.setRequireApproval(dto.getRequireApproval());
    }
}
