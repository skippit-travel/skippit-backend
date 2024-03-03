package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.repository.availability.AvailabilityDateRepository;
import com.tnt.skipper.repository.availability.AvailabilityRepository;
import com.tnt.skipper.service.AbstractService;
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
	public static final String SPRING_KEY = "com.tnt.skipper.service.availability.AvailabilityService";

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

    public void deleteDates(List<Long> dates) {
        availabilityDateRepository.deleteAllByIdIn(dates);
    }

    public void deleteDates(LocalDate startDate, LocalDate endDate) {
        availabilityDateRepository.deleteAllByDateRange(startDate, endDate);
    }

    public void deleteDatesByCrew(Long crewId) {
        availabilityDateRepository.deleteAllByAvailabilityCrewId(crewId);
    }
}
