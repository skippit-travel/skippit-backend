package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OperatorResponse(@NotNull String name, String phone, String email) {
    public static OperatorResponse from(Operator operator) {
        if (operator == null) return null;
        return new OperatorResponse(operator.getName(), operator.getPhone(), operator.getEmail());
    }
}
