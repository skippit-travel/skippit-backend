package com.skippit.nausys.util.transform;

import com.skippit.nausys.model.Season;
import com.skippit.nausys.model.SeasonLocationAssoc;
import com.skippit.nausys.dto.NAUSYS_RestSeason;
import com.skippit.nausys.util.transform.clone.TransformNssLocation;

public class TransformSeason {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformSeason() {}

    public static Season get(Long id) {
        return Season.builder()
                .nausysId(id)
                .build();
    }

    public static Season fromNausys(NAUSYS_RestSeason dto) {
        return Season.builder()
                .nausysId(dto.getId())
                .season(dto.getSeason())
                .from(dto.getFrom())
                .to(dto.getTo())
                .defaultSeason(dto.getDefaultSeason())
                .charterCompany(TransformCharterCompany.get(dto.getCharterCompanyId()))
                .build();
    }

    public static SeasonLocationAssoc fromNausys(Long seasonId, Long locationId) {
        return SeasonLocationAssoc.builder()
                .id(new SeasonLocationAssoc.ID(seasonId, locationId))
                .season(TransformSeason.get(seasonId))
                .location(TransformNssLocation.getLocation(locationId))
                .build();
    }
}
