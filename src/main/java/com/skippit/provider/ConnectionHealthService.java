package com.skippit.provider;

import com.skippit.common.Status;
import com.skippit.location.GeographyService;
import com.skippit.yacht.YachtOffers;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ConnectionHealthService {
    private static final String YACHT_RECORD = "YACHT";
    private static final Duration CATALOGUE_DUE = Duration.ofHours(26);

    private final ProviderConnectionRepository connections;
    private final ImportRunRepository runs;
    private final ImportScopeRepository scopes;
    private final SupplierRecordRepository records;
    private final ExternalRefRepository refs;
    private final PlaceReviewRepository reviews;
    private final GeographyService geography;
    private final YachtOffers offers;
    private final Map<ProviderType, CatalogueProvider> catalogues;

    public ConnectionHealthService(
            ProviderConnectionRepository connections,
            ImportRunRepository runs,
            ImportScopeRepository scopes,
            SupplierRecordRepository records,
            ExternalRefRepository refs,
            PlaceReviewRepository reviews,
            GeographyService geography,
            YachtOffers offers,
            List<CatalogueProvider> catalogues
    ) {
        this.connections = connections;
        this.runs = runs;
        this.scopes = scopes;
        this.records = records;
        this.refs = refs;
        this.reviews = reviews;
        this.geography = geography;
        this.offers = offers;
        this.catalogues = catalogues.stream().collect(Collectors.toMap(CatalogueProvider::type, Function.identity()));
    }

    public ConnectionHealthResponse health(Long id) {
        ProviderConnection connection = connections.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        LocalDateTime now = LocalDateTime.now();
        Optional<ImportRun> attempt = runs.findFirstByConnectionIdAndKindAndScopeOrderByIdDesc(id, ImportScopeKind.CATALOGUE, ImportRun.FULL_CATALOGUE);
        Optional<ImportRun> complete = runs.findFirstByConnectionIdAndKindAndScopeAndOutcomeOrderByIdDesc(id, ImportScopeKind.CATALOGUE, ImportRun.FULL_CATALOGUE, ImportOutcome.COMPLETE);
        List<SupplierRecord> yachts = records.findCurrent(id, YACHT_RECORD, null);
        Map<String, Integer> outcomes = new TreeMap<>();
        yachts.forEach(record -> outcomes.merge(Objects.requireNonNullElse(record.getOutcome(), "PENDING"), 1, Integer::sum));
        Set<Long> vessels = refs.findAllByConnectionIdAndKind(id, ExternalRefKind.VESSEL).stream()
                .filter(ref -> ref.getStatus() == Status.ACTIVE && ref.getVessel() != null)
                .map(ref -> ref.getVessel().getId())
                .collect(Collectors.toSet());
        Set<Long> searchable = offers.searchableVessels(vessels, geography.tree());
        CatalogueProvider catalogue = catalogues.get(connection.getProvider());
        var coverage = catalogue == null ? CatalogueProvider.Occupancy.EMPTY : catalogue.occupancy(connection, null, null);
        int staleListings = !connection.isCanSync() || connection.getStatus() != Status.ACTIVE ? 0
                : (int) searchable.stream().filter(coverage.staleYears()::containsKey).count();
        long openReviews = reviews.countByConnectionIdAndStatus(id, Status.ACTIVE);
        List<ImportScope> connectionScopes = scopes.findAllByConnectionIdOrderByKindAscScopeAsc(id).stream()
                .filter(scope -> scope.getKind() != ImportScopeKind.OCCUPANCY || coverage.scopes().contains(scope.getScope()))
                .toList();

        List<String> warnings = new ArrayList<>();
        if (connection.getProvider() != ProviderType.LOCAL && connection.isCanSync()) {
            if (complete.isEmpty()) {
                warnings.add("No catalogue download has completed yet");
            } else if (complete.get().getFinishedAt() != null && complete.get().getFinishedAt().isBefore(now.minus(CATALOGUE_DUE))) {
                warnings.add("The last complete catalogue download is more than " + CATALOGUE_DUE.toHours() + " hours old");
            }
        }
        connectionScopes.stream().filter(scope -> scope.getFailure() != null)
                .forEach(scope -> warnings.add(scope.getKind() + " " + scope.getScope() + " failed: " + scope.getFailure()));
        if (!yachts.isEmpty() && searchable.isEmpty()) warnings.add("No listing from this connection is searchable");
        if (staleListings > 0) warnings.add("Some dates are hidden on " + staleListings + " of " + searchable.size() + " searchable listings until availability refreshes");
        if (openReviews > 0) warnings.add(openReviews == 1 ? "1 place review is waiting" : openReviews + " place reviews are waiting");

        Long hoursSinceComplete = complete.map(ImportRun::getFinishedAt).map(finished -> Duration.between(finished, now).toHours()).orElse(null);
        return new ConnectionHealthResponse(
                id,
                attempt.map(ImportRun::getInsertedAt).orElse(null),
                complete.map(ImportRun::getFinishedAt).orElse(null),
                hoursSinceComplete,
                yachts.size(),
                outcomes,
                vessels.size(),
                searchable.size(),
                staleListings,
                openReviews,
                warnings,
                connectionScopes.stream().map(ConnectionHealthResponse.Scope::from).toList(),
                runs.findTop20ByConnectionIdOrderByIdDesc(id).stream().map(ImportRunResponse::from).toList()
        );
    }

    public List<SupplierRecordResponse> records(Long id, String outcome) {
        connections.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return records.findCurrent(id, YACHT_RECORD, outcome).stream().map(SupplierRecordResponse::from).toList();
    }
}
