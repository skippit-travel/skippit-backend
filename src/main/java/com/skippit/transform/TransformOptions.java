package com.skippit.transform;

import com.skippit.utils.ListUtils;
import lombok.Builder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Builder
public class TransformOptions {
    private List<String> fields = new ArrayList<>();

    /**
     *
     * @param fields Add fields to be added to the DTO
     * @return This to enable chaining
     */
    public static TransformOptions of(String ...fields) {
        return TransformOptions.builder()
            .fields(Arrays.asList(fields))
            .build();
    }

    /**
     *
     * @param field Add field to be added to the DTO
     * @return This to enable chaining
     */
    public TransformOptions addField(String field) {
        this.fields.add(field);
        return this;
    }

    /**
     *
     * @param field The field to look for
     * @return Is the {@param field} included in fields
     */
    public boolean has(String field) {
        if ( ListUtils.isEmpty(this.fields) ) return false;
        return (
            this.fields.contains(field) ||
            this.fields.stream().anyMatch(f -> f.startsWith(field + "."))
        );
    }

    /**
     *
     * @param fields The fields to look for
     * @return Are the {@param fields} included in fields
     */
    public boolean hasAny(String ...fields) {
        if ( ListUtils.isEmpty(this.fields) ) return false;
        return !Collections.disjoint(this.fields, Arrays.asList(fields));
    }

    /**
     * Retrieves the provided value if the specified field exists in the current instance, otherwise returns null.
     *
     * @param <T>   The type of the value to be returned.
     * @param field The field to check for existence.
     * @param value The value to be returned if the field is present.
     * @return The provided value if the field exists; otherwise, null.
     */
    public <T> T get(String field, T value) {
        if ( this.has(field) ) return value;
        return null;
    }

    /**
     * Retrieves a new instance of TransformOptions by filtering the fields based on the given prefix.
     *
     * @param prefix String
     * @return TransformOptions
     */
    public TransformOptions getObject(String prefix) {
        return TransformOptions.of(
            this.fields.stream()
                .filter(field -> field.startsWith(prefix + "."))
                .map(field -> field.split("\\.")[1])
                .toArray(String[]::new)
        );
    }
}
