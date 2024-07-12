package com.skippit.service.availability;

import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.repository.availability.AvailabilityDateRepository;
import com.skippit.repository.availability.AvailabilityRepository;
import com.skippit.service.AbstractService;
import com.skippit.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Service(AvailabilityService.SPRING_KEY)
public class AvailabilityService extends AbstractService<Availability, AvailabilityRepository> {
	public static final String SPRING_KEY = "com.skippit.service.availability.AvailabilityService";

    private final AvailabilityDateRepository availabilityDateRepository;


	/**
     * Constructor
     *
     * @param repo AvailabilityRepository
     * @param availabilityDateRepository AvailabilityDateRepository
     */
	@Autowired
	public AvailabilityService(
            AvailabilityRepository repo,
            AvailabilityDateRepository availabilityDateRepository
    ) {
		super(repo);
        this.availabilityDateRepository = availabilityDateRepository;
    }

    public Optional<Availability> findByCrewId(Long crewId) {
        return getRepo().findByCrewId(crewId);
    }

    public List<AvailabilityDate> findAllDates(@Nullable Specification<AvailabilityDate> specification) {
        return availabilityDateRepository.findAll(specification);
    }

    public List<AvailabilityDate> saveDates(List<AvailabilityDate> dates) {
        return availabilityDateRepository.saveAll(dates);
    }

    public void deleteDates(Long crewId, LocalDate startDate, LocalDate endDate) {
        availabilityDateRepository.deleteAllByDateRange(crewId, startDate, endDate);
    }

    public void deleteFutureDatesByCrew(Long crewId, String timezone) {
        LocalDate now = DateUtils.nowZoned(timezone);
        availabilityDateRepository.deleteAllByAvailabilityCrewIdAndDateGreaterThanEqual(crewId, now);
    }
}
