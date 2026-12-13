package com.skippit.nausys;

import com.skippit.provider.ExternalRef;
import com.skippit.provider.ExternalRefKind;
import com.skippit.provider.ExternalRefRepository;
import com.skippit.provider.ProviderConnectionRepository;
import com.skippit.yacht.Vessel;
import com.skippit.yacht.VesselOccupancy;
import com.skippit.yacht.VesselOccupancyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class NausysOccupancyStore {
    private final ExternalRefRepository refs;
    private final VesselOccupancyRepository occupancies;
    private final ProviderConnectionRepository connections;

    public NausysOccupancyStore(ExternalRefRepository refs, VesselOccupancyRepository occupancies, ProviderConnectionRepository connections) {
        this.refs = refs;
        this.occupancies = occupancies;
        this.connections = connections;
    }

    public void replace(Long connectionId, String company, String scope, List<NausysOccupancy.Row> rows, LocalDateTime retrievedAt) {
        Map<String, Vessel> vessels = refs.findAllByConnectionIdAndKindAndScope(connectionId, ExternalRefKind.VESSEL, company).stream()
                .collect(Collectors.toMap(ExternalRef::getExternalKey, ExternalRef::getVessel));
        occupancies.deleteScope(connectionId, scope);
        occupancies.saveAll(rows.stream()
                .filter(row -> vessels.containsKey(row.yachtId()))
                .filter(row -> row.from().isBefore(row.to()))
                .map(row -> VesselOccupancy.builder()
                        .vessel(vessels.get(row.yachtId()))
                        .connection(connections.getReferenceById(connectionId))
                        .scope(scope)
                        .externalId(row.externalId())
                        .kind(row.kind())
                        .from(row.from())
                        .to(row.to())
                        .checkInTime(row.checkInTime())
                        .checkOutTime(row.checkOutTime())
                        .optionExpiresAt(row.optionExpiresAt())
                        .retrievedAt(retrievedAt)
                        .build())
                .toList());
    }

    public void recordRead(Long connectionId, LocalDateTime startedAt, List<String> failures) {
        connections.findById(connectionId).ifPresent(connection -> {
            if (failures.isEmpty()) {
                connection.setReadAt(startedAt);
                connection.setFailure(null);
                connection.setFailedAt(null);
                return;
            }
            connection.setReadAt(null);
            if (connection.getFailure() == null) connection.setFailedAt(LocalDateTime.now());
            connection.setFailure(String.join("; ", failures));
        });
    }
}
