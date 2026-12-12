package com.skippit.provider;

import java.util.List;

public interface CatalogueProvider {
    ProviderType type();

    List<ImportRun> importYachts(ProviderConnection connection, ImportRequest request);
}
