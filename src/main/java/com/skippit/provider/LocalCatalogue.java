package com.skippit.provider;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Component
public class LocalCatalogue implements CatalogueProvider {
    private final YachtImporter importer;

    public LocalCatalogue(YachtImporter importer) {
        this.importer = importer;
    }

    @Override
    public ProviderType type() {
        return ProviderType.LOCAL;
    }

    @Override
    public List<ImportRun> importYachts(ProviderConnection connection, ImportRequest request) {
        if (request.yachts() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner-managed data needs its yachts");
        }
        return List.of(importer.apply(connection, request, "", request.yachts(), true));
    }
}
