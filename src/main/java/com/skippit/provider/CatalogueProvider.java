package com.skippit.provider;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

public interface CatalogueProvider {
    ProviderType type();

    default void download(ProviderConnection connection, ImportTrigger trigger) {
    }

    default void downloadScope(ProviderConnection connection, ImportScopeKind kind, String scope) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "The provider keeps no scopes to retry");
    }

    List<ImportRun> apply(ProviderConnection connection, ImportRequest request);

    default void refreshOccupancy(ProviderConnection connection) {
    }

    default Set<Long> staleVessels(ProviderConnection connection) {
        return Set.of();
    }
}
