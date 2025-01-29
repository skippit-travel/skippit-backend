package com.skippit.service.product.crew;

import com.skippit.repository.product.crew.assoc.CrewAreaGroupAssocRepository;
import com.skippit.repository.product.crew.assoc.CrewLanguageAssocRepository;
import com.skippit.repository.product.crew.assoc.CrewRegionAssocRepository;
import com.skippit.repository.product.crew.assoc.CrewTypeAssocRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author TnT
 *
 */
@Service(CrewAssociationsService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class CrewAssociationsService {
	public static final String SPRING_KEY = "com.skippit.service.crew.CrewAssociationsService";

	private final Logger logger = LoggerFactory.getLogger(CrewAssociationsService.class);

	private final CrewTypeAssocRepository crewTypeAssocRepo;
    private final CrewRegionAssocRepository crewRegionAssocRepo;
	private final CrewLanguageAssocRepository crewLanguageAssocRepo;
	private final CrewAreaGroupAssocRepository crewAreaGroupAssocRepo;

	/**
	 * Constructor
	 *
	 * @param crewTypeAssocRepo CrewTypeAssocRepository
     * @param crewRegionAssocRepo CrewRegionAssocRepository
	 * @param crewLanguageAssocRepo CrewLanguageAssocRepository
	 * @param crewAreaGroupAssocRepo CrewAreaGroupAssocRepository
	 */
	@Autowired
	public CrewAssociationsService(
			CrewTypeAssocRepository crewTypeAssocRepo,
            CrewRegionAssocRepository crewRegionAssocRepo,
			CrewLanguageAssocRepository crewLanguageAssocRepo,
			CrewAreaGroupAssocRepository crewAreaGroupAssocRepo
	) {
		this.crewTypeAssocRepo = crewTypeAssocRepo;
        this.crewRegionAssocRepo = crewRegionAssocRepo;
		this.crewLanguageAssocRepo = crewLanguageAssocRepo;
		this.crewAreaGroupAssocRepo = crewAreaGroupAssocRepo;
	}

	/**
	 * Delete old associations
	 *
	 * @param crew Crew for which to delete associations
	 */
	public void deleteAssociations(Long crew) {
		crewTypeAssocRepo.deleteAllByCrewId(crew);
        crewRegionAssocRepo.deleteAllByCrewId(crew);
		crewLanguageAssocRepo.deleteAllByCrewId(crew);
		crewAreaGroupAssocRepo.deleteAllByCrewId(crew);
	}
}
