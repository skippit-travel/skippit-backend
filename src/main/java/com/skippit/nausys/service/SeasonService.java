package com.skippit.nausys.service;

import com.skippit.nausys.model.Season;
import com.skippit.nausys.model.SeasonLocationAssoc;
import com.skippit.nausys.repository.CharterCompanyRepository;
import com.skippit.nausys.repository.NssLocationRepository;
import com.skippit.nausys.repository.SeasonLocationAssocRepository;
import com.skippit.nausys.repository.SeasonRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service
public class SeasonService extends AbstractService<Season, SeasonRepository>  {
    private final NssLocationRepository nssLocationRepository;
    private final CharterCompanyRepository charterCompanyRepository;
    private final SeasonLocationAssocRepository seasonLocationAssocRepository;

    protected SeasonService(
            SeasonRepository repo,
            NssLocationRepository nssLocationRepository,
            CharterCompanyRepository charterCompanyRepository,
            SeasonLocationAssocRepository seasonLocationAssocRepository
    ) {
        super(repo);
        this.nssLocationRepository = nssLocationRepository;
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
                        .location(nssLocationRepository.getReferenceById(assoc.getLocation().getId()))
                        .build()
                )
                .toList()
        );
    }
}
