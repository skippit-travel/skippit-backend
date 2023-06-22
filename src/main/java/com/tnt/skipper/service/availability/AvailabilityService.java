package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.repository.availability.AvailabilityDateRepository;
import com.tnt.skipper.repository.availability.AvailabilityPeriodRepository;
import com.tnt.skipper.repository.availability.AvailabilityRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Service(AvailabilityService.SPRING_KEY)
public class AvailabilityService extends AbstractService<Availability, AvailabilityRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.availability.AvailabilityService";

    private final AvailabilityDateRepository availabilityDateRepository;
    private final AvailabilityPeriodRepository availabilityPeriodRepository;


	/**
     * Constructor
     *
     * @param repo AvailabilityRepository
     * @param availabilityDateRepository AvailabilityDateRepository
     * @param availabilityPeriodRepository AvailabilityPeriodRepository
     */
	@Autowired
	public AvailabilityService(
            AvailabilityRepository repo,
            AvailabilityDateRepository availabilityDateRepository,
            AvailabilityPeriodRepository availabilityPeriodRepository
    ) {
		super(repo);
        this.availabilityDateRepository = availabilityDateRepository;
        this.availabilityPeriodRepository = availabilityPeriodRepository;
    }

    public List<AvailabilityPeriod> savePeriods(List<AvailabilityPeriod> periods) {
        return availabilityPeriodRepository.saveAll(periods);
    }

    public Optional<Availability> findByAccountId(Long accountId) {
        return getRepo().findByAccountId(accountId);
    }

    public List<AvailabilityPeriod> findAllPeriods(@Nullable Specification<AvailabilityPeriod> specification) {
        return availabilityPeriodRepository.findAll(specification);
    }

    public List<AvailabilityDate> findAllDates(@Nullable Specification<AvailabilityDate> specification) {
        return availabilityDateRepository.findAll(specification);
    }

    public void deletePeriods(List<Long> ids) {
        deleteDatesByPeriods(ids);
        availabilityPeriodRepository.deleteAllByIdIn(ids);
    }

    public void deleteDates(List<Long> dates) {
        availabilityDateRepository.deleteAllByIdIn(dates);
    }

    public void deleteDatesByPeriods(List<Long> periodIds) {
        availabilityDateRepository.deleteAllByAvailabilityPeriodIdIn(periodIds);
    }
}
