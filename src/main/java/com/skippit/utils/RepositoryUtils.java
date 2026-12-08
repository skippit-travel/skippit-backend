package com.skippit.utils;

import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.Optional;

public class RepositoryUtils {
    private RepositoryUtils() {}

    public static Sort getOrderList(String[] sort) {
        return Sort.by(
            Arrays.stream(Optional.ofNullable(sort).orElse(new String[] {}))
                .map(s -> s.split(":"))
                .map(s -> new Sort.Order(Sort.Direction.valueOf(s[1]), s[0]))
                .toList()
        );
    }
}
