package com.skippit.transform;

import com.skippit.utils.ListUtils;
import lombok.Builder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Builder
public class TransformOptions {
    private List<String> fields = new ArrayList<>();

    public static TransformOptions of(String ...fields) {
        return TransformOptions.builder()
            .fields(Arrays.asList(fields))
            .build();
    }

    public boolean has(String field) {
        if ( ListUtils.isEmpty(this.fields) ) return false;
        return (
            this.fields.contains(field) ||
            this.fields.stream().anyMatch(f -> f.startsWith(field + "."))
        );
    }

    public <T> T get(String field, T value) {
        if ( this.has(field) ) return value;
        return null;
    }

    public TransformOptions getObject(String prefix) {
        return TransformOptions.of(
            this.fields.stream()
                .filter(field -> field.startsWith(prefix + "."))
                .map(field -> field.split("\\.")[1])
                .toArray(String[]::new)
        );
    }
}
