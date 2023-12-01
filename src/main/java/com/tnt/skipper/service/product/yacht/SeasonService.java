package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.Season;
import com.tnt.skipper.model.product.yacht.SeasonLocationAssoc;
import com.tnt.skipper.repository.product.yacht.CharterCompanyRepository;
import com.tnt.skipper.repository.product.yacht.LocationRepository;
import com.tnt.skipper.repository.product.yacht.SeasonLocationAssocRepository;
import com.tnt.skipper.repository.product.yacht.SeasonRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(SeasonService.SPRING_KEY)
public class SeasonService extends AbstractService<Season, SeasonRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.SeasonService";

    private final LocationRepository locationRepository;
    private final CharterCompanyRepository charterCompanyRepository;
    private final SeasonLocationAssocRepository seasonLocationAssocRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param locationRepository LocationRepository
     * @param charterCompanyRepository CharterCompanyRepository
     * @param seasonLocationAssocRepository SeasonLocationAssocRepository
     */
    @Autowired
    protected SeasonService(
            SeasonRepository repo,
            LocationRepository locationRepository,
            CharterCompanyRepository charterCompanyRepository,
            SeasonLocationAssocRepository seasonLocationAssocRepository
    ) {
        super(repo);
        this.locationRepository = locationRepository;
        this.charterCompanyRepository = charterCompanyRepository;
        this.seasonLocationAssocRepository = seasonLocationAssocRepository;
    }

    public List<Season> saveSeasons(List<Season> seasons) {
        UnaryOperator<Season> fetchCompanyReference = (Season season) -> season.toBuilder()
            .charterCompany(season.getCharterCompany().getId() != null
                ? charterCompanyRepository.getReferenceById(season.getCharterCompany().getId())
                : null
            ).build();

        return getRepo().saveAll(
            seasons.stream()
                .map(fetchCompanyReference)
                .toList()
        );
    }

    public List<SeasonLocationAssoc> saveLocations(List<SeasonLocationAssoc> locationAssocs) {
        return seasonLocationAssocRepository.saveAll(
            locationAssocs.stream()
                .map(assoc -> assoc.toBuilder()
                        .season(getRepo().getReferenceById(assoc.getSeason().getId()))
                        .location(locationRepository.getReferenceById(assoc.getLocation().getId()))
                        .build()
                )
                .toList()
        );
    }
}
