package com.skippit.common;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Optional;

public class RepositoryUtils {
    private RepositoryUtils() {}

    public static Sort getOrderList(String[] sort) {
        return Sort.by(
            Arrays.stream(Optional.ofNullable(sort).orElse(new String[] {}))
                .map(RepositoryUtils::toOrder)
                .toList()
        );
    }

    private static Sort.Order toOrder(String sort) {
        String[] parts = sort.split(":");
        if (parts.length != 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        try {
            return new Sort.Order(Sort.Direction.fromString(parts[1]), parts[0]);
        }
        catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
