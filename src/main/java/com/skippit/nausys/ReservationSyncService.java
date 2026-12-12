package com.skippit.nausys;

import com.skippit.nausys.dto.NAUSYS_RestOccupancyReservation;
import com.skippit.provider.ExternalRef;
import com.skippit.provider.ExternalRefKind;
import com.skippit.provider.ExternalRefRepository;
import com.skippit.provider.ProviderConnection;
import com.skippit.yacht.Vessel;
import com.skippit.yacht.VesselOccupancy;
import com.skippit.yacht.VesselOccupancyRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationSyncService {
    @PersistenceContext
    private EntityManager entityManager;

    private final ExternalRefRepository refs;
    private final VesselOccupancyRepository occupancies;

    public ReservationSyncService(ExternalRefRepository refs, VesselOccupancyRepository occupancies) {
        this.refs = refs;
        this.occupancies = occupancies;
    }

    @Transactional(readOnly = true)
    public List<CompanySeason> findSeasons(Long connectionId, LocalDate from) {
        return entityManager.createQuery(
                        "SELECT new com.skippit.nausys.CompanySeason(r.scope, MAX(d.date)) " +
                        "FROM ExternalRef r " +
                        "JOIN Yacht y ON y.vessel = r.vessel " +
                        "JOIN AvailabilityDate d ON d.availability.product.id = y.id " +
                        "WHERE r.connection.id = :connectionId " +
                        "AND r.kind = com.skippit.provider.ExternalRefKind.VESSEL " +
                        "AND y.current = TRUE " +
                        "AND y.status = com.skippit.common.Status.ACTIVE " +
                        "AND d.date >= :from " +
                        "GROUP BY r.scope", CompanySeason.class)
                .setParameter("connectionId", connectionId)
                .setParameter("from", from)
                .getResultList();
    }

    public void replaceReservations(ProviderConnection connection, String companyId, List<NAUSYS_RestOccupancyReservation> reservations) {
        Map<String, Vessel> vessels = refs.findAllByConnectionIdAndKindAndScope(connection.getId(), ExternalRefKind.VESSEL, companyId).stream()
                .collect(Collectors.toMap(ExternalRef::getExternalKey, ExternalRef::getVessel));
        occupancies.deleteFromConnection(connection.getId(), vessels.values().stream().map(Vessel::getId).toList());
        occupancies.saveAll(reservations.stream()
                .filter(reservation -> vessels.containsKey(String.valueOf(reservation.getYachtId())))
                .filter(reservation -> reservation.getPeriodFrom() != null && reservation.getPeriodTo() != null
                        && reservation.getPeriodFrom().isBefore(reservation.getPeriodTo()))
                .map(reservation -> VesselOccupancy.builder()
                        .vessel(vessels.get(String.valueOf(reservation.getYachtId())))
                        .connection(connection)
                        .from(reservation.getPeriodFrom())
                        .to(reservation.getPeriodTo())
                        .build())
                .toList());
    }
}
