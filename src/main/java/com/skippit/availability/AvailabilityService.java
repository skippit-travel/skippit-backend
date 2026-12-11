package com.skippit.availability;

import com.skippit.common.AbstractService;
import com.skippit.common.DateUtils;
import com.skippit.product.BookingManagerSource;
import com.skippit.skipper.Skipper;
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

    public List<CompanySeason> findCompanySeasons(BookingManagerSource source, LocalDate from) {
        return availabilityDateRepository.findCompanySeasons(source, from);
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
