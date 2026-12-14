package com.skippit.provider;

import com.skippit.common.Status;
import com.skippit.common.Trip;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
public class AvailabilityFreshness {
    private final ProviderConnectionRepository connections;
    private final Map<ProviderType, CatalogueProvider> catalogues;

    public AvailabilityFreshness(ProviderConnectionRepository connections, List<CatalogueProvider> catalogues) {
        this.connections = connections;
        this.catalogues = catalogues.stream().collect(Collectors.toMap(CatalogueProvider::type, Function.identity()));
    }

    public Set<Long> staleVessels(Trip trip) {
        return coverage(trip, null).flatMap(status -> status.staleYears().keySet().stream()).collect(Collectors.toSet());
    }

    public Map<Long, Set<Integer>> staleYearsByVessel(Trip window) {
        Map<Long, Set<Integer>> stale = new HashMap<>();
        coverage(window, null).forEach(status -> status.staleYears().forEach((id, years) ->
                stale.computeIfAbsent(id, key -> new HashSet<>()).addAll(years)));
        return stale;
    }

    public Set<Integer> staleYears(Long vesselId) {
        return coverage(null, vesselId).flatMap(status -> status.staleYears().getOrDefault(vesselId, Set.of()).stream()).collect(Collectors.toSet());
    }

    private Stream<CatalogueProvider.Occupancy> coverage(Trip trip, Long vesselId) {
        return connections.findAllByStatusAndCanSyncTrueOrderById(Status.ACTIVE).stream()
                .filter(connection -> catalogues.containsKey(connection.getProvider()))
                .map(connection -> catalogues.get(connection.getProvider()).occupancy(connection, trip, vesselId));
    }
}
