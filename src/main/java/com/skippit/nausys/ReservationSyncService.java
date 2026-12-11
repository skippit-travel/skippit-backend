package com.skippit.nausys;

import com.skippit.availability.ExternalReservation;
import com.skippit.availability.ExternalReservationRepository;
import com.skippit.nausys.dto.NAUSYS_RestOccupancyReservation;
import com.skippit.product.BookingManagerSource;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReservationSyncService {
    private final YachtService yachtService;
    private final ExternalReservationRepository externalReservationRepository;

    public ReservationSyncService(YachtService yachtService, ExternalReservationRepository externalReservationRepository) {
        this.yachtService = yachtService;
        this.externalReservationRepository = externalReservationRepository;
    }

    public void replaceReservations(String companyId, List<NAUSYS_RestOccupancyReservation> reservations) {
        Map<String, Yacht> yachts = yachtService.findAllActiveFromCompany(BookingManagerSource.NAUSYS, companyId)
                .stream()
                .collect(Collectors.toMap(yacht -> yacht.getExternalSource().getId(), Function.identity()));
        externalReservationRepository.deleteAllFromCompany(BookingManagerSource.NAUSYS, companyId);
        externalReservationRepository.saveAll(reservations.stream()
                .filter(reservation -> yachts.containsKey(String.valueOf(reservation.getYachtId())))
                .map(reservation -> ExternalReservation.builder()
                        .product(yachts.get(String.valueOf(reservation.getYachtId())))
                        .from(reservation.getPeriodFrom())
                        .to(reservation.getPeriodTo())
                        .build())
                .toList());
    }
}
