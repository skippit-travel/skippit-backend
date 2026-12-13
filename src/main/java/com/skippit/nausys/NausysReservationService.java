package com.skippit.nausys;

import com.skippit.common.AbstractService;
import com.skippit.nausys.dto.NAUSYS_RestYachtReservation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class NausysReservationService extends AbstractService<NausysReservation, NausysReservationRepository> {
    public NausysReservationService(NausysReservationRepository repo) {
        super(repo);
    }

    // in its own transaction, to see what record() saved during the caller's
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public Optional<NausysReservation> findById(Long bookingId) {
        return super.findById(bookingId);
    }

    @Transactional(readOnly = true)
    public List<NausysReservation> findAllById(Collection<Long> bookingIds) {
        return repo.findAllById(bookingIds);
    }

    // in its own transaction: a booking that rolls back must not lose the id of what Nausys already holds
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NausysReservation record(Long bookingId, NAUSYS_RestYachtReservation reservation) {
        return repo.save(NausysReservation.of(bookingId, reservation));
    }
}
