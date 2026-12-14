package com.skippit.provider;

import com.skippit.common.Trip;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CatalogueProvider {
    ProviderType type();

    default void download(ProviderConnection connection, ImportTrigger trigger) {
    }

    default void downloadScope(ProviderConnection connection, ImportScopeKind kind, String scope) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "The provider keeps no scopes to retry");
    }

    List<ImportRun> apply(ProviderConnection connection, ImportRequest request);

    default Map<String, List<SuppliedYacht>> supply(ProviderConnection connection) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "The provider cannot list its yachts");
    }

    default boolean ownerAccess() {
        return false;
    }

    default void refreshOccupancy(ProviderConnection connection) {
    }

    record Occupancy(Set<String> scopes, Map<Long, Set<Integer>> staleYears) {
        public static final Occupancy EMPTY = new Occupancy(Set.of(), Map.of());
    }

    default Occupancy occupancy(ProviderConnection connection, Trip trip, Long vesselId) {
        return Occupancy.EMPTY;
    }
}
