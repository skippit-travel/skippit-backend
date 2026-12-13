package com.skippit.provider;

import com.skippit.common.Status;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AvailabilityFreshness {
    private final ProviderConnectionRepository connections;
    private final Map<ProviderType, CatalogueProvider> catalogues;

    public AvailabilityFreshness(ProviderConnectionRepository connections, List<CatalogueProvider> catalogues) {
        this.connections = connections;
        this.catalogues = catalogues.stream().collect(Collectors.toMap(CatalogueProvider::type, Function.identity()));
    }

    public Set<Long> staleVessels() {
        Set<Long> stale = new HashSet<>();
        for (ProviderConnection connection : connections.findAllByStatusAndCanSyncTrueOrderById(Status.ACTIVE)) {
            CatalogueProvider catalogue = catalogues.get(connection.getProvider());
            if (catalogue != null) stale.addAll(catalogue.staleVessels(connection));
        }
        return stale;
    }
}
