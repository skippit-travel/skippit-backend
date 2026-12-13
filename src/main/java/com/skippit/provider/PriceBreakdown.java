package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PriceBreakdown(
        @NotNull Integer listPrice,
        @NotNull Integer discount,
        @NotNull Integer boatPrice,
        @NotNull @JsonInclude List<Extra> payNow,
        @NotNull @JsonInclude List<Extra> included,
        @NotNull @JsonInclude List<Extra> atBase,
        Integer deposit,
        @NotNull String currency
) implements Serializable {
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Extra(@NotNull String name, Integer amount) implements Serializable {}

    public int payNowTotal() {
        return payNow.stream().mapToInt(extra -> extra.amount() == null ? 0 : extra.amount()).sum();
    }
}
