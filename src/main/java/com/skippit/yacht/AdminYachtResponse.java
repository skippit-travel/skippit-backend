package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.provider.ExternalRef;
import com.skippit.provider.ProviderConnection;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminYachtResponse(
        @NotNull Long id,
        @NotNull Long vessel,
        @NotNull String name,
        @NotNull Status status,
        boolean current,
        @NotNull ListingManager manager,
        Long owner,
        OperatorResponse operator,
        @NotNull CharterType charterType,
        Integer maxPersons,
        Long specsSource,
        Long presentationSource,
        Long bookingSource,
        int bookingSourceVersion,
        int termsVersion,
        ListingPause paused,
        ListingReview review,
        boolean sellable,
        List<Reference> references
) {
    public record Reference(@NotNull Long id, @NotNull Long connection, @NotNull String scope, @NotNull String key) {
        static Reference from(ExternalRef ref) {
            return new Reference(ref.getId(), ref.getConnection().getId(), ref.getScope(), ref.getExternalKey());
        }
    }

    public static AdminYachtResponse from(Yacht yacht, List<ExternalRef> references) {
        return new AdminYachtResponse(
                yacht.getId(),
                yacht.getVessel().getId(),
                yacht.getName(),
                yacht.getStatus(),
                Boolean.TRUE.equals(yacht.getCurrent()),
                yacht.getManager(),
                yacht.getUser() != null ? yacht.getUser().getId() : null,
                OperatorResponse.from(yacht.getOperator()),
                yacht.getCharterType(),
                yacht.getMaxPersons(),
                id(yacht.getSpecsConnection()),
                id(yacht.getPresentationConnection()),
                id(yacht.getBookingConnection()),
                yacht.getBookingSourceVersion(),
                yacht.getTermsVersion(),
                yacht.getPaused(),
                yacht.getReview(),
                yacht.isSellable(),
                references.stream().map(Reference::from).toList()
        );
    }

    private static Long id(ProviderConnection connection) {
        return connection == null ? null : connection.getId();
    }
}
