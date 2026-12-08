package com.skippit.service.availability;

import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.skipper.Skipper;
import com.skippit.repository.availability.AvailabilityDateRepository;
import com.skippit.repository.availability.AvailabilityRepository;
import com.skippit.service.AbstractService;
import com.skippit.transform.TransformAvailability;
import com.skippit.transform.TransformAvailabilityDate;
import com.skippit.utils.DateUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AvailabilityService extends AbstractService<Availability, AvailabilityRepository> {
    private final AvailabilityDateRepository availabilityDateRepository;

    public AvailabilityService(
            AvailabilityRepository repo,
            AvailabilityDateRepository availabilityDateRepository
    ) {
        super(repo);
        this.availabilityDateRepository = availabilityDateRepository;
    }

    public Optional<Availability> findByProductId(Long productId) {
        return repo.findByProductId(productId);
    }

    public List<Availability> findAllByProductIds(List<Long> productIds) {
        return repo.findAllByProductIdIn(productIds);
    }

    public List<AvailabilityDate> findAllDates(Specification<AvailabilityDate> specification) {
        return availabilityDateRepository.findAll(specification);
    }

    public List<AvailabilityDate> saveDates(List<AvailabilityDate> dates) {
        return availabilityDateRepository.saveAll(dates);
    }

    public void deleteDates(List<Long> ids) {
        availabilityDateRepository.deleteAllById(ids);
    }

    public void deleteDates(Long productId, LocalDate startDate, LocalDate endDate) {
        availabilityDateRepository.deleteAllByDateRange(productId, startDate, endDate);
    }

    public void deleteFutureDatesByProduct(Long productId, String timezone) {
        LocalDate now = DateUtils.nowZoned(timezone);
        availabilityDateRepository.deleteAllByAvailabilityProductIdAndDateGreaterThanEqual(productId, now);
    }

    public void deleteDatesBySource(BookingManagerSource source) {
        availabilityDateRepository.deleteAllByAvailabilityProductExternalSourceSource(source);
    }

    public List<AvailabilityDate> replaceDates(Skipper skipper, LocalDate startDate, LocalDate endDate, Integer amount, Integer discount) {
        deleteDates(skipper.getId(), startDate, endDate);
        Availability availability = findByProductId(skipper.getId())
                .orElseGet(() -> save(TransformAvailability.get(skipper)));
        return saveDates(TransformAvailabilityDate.get(availability, startDate, endDate, amount, discount));
    }
}
