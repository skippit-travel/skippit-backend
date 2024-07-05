package com.tnt.skipper.transform;

import com.tnt.skipper.utils.ListUtils;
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
