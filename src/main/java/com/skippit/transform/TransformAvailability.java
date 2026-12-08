package com.skippit.transform;

import com.skippit.dto.availability.AvailabilityDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.base.Status;
import com.skippit.model.product.Product;
import com.skippit.model.product.skipper.Skipper;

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
