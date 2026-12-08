package com.skippit.specifications.search;

import com.skippit.model.area.Area;
import com.skippit.model.area.AreaGroup;
import com.skippit.model.language.Language;
import com.skippit.model.location.Location;
import com.skippit.model.location.Region;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.CrewType;
import com.skippit.model.qualification.LicenceType;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class SearchCrewSpecs {
    private SearchCrewSpecs() {}

    public static Specification<Crew> id(Long id) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            return criteriaBuilder.equal(root.get("id"), id);
        };
    }

    public static Specification<Crew> hasTypes(List<CrewType> types) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Crew, CrewType> join = root.join("types", JoinType.LEFT);
            return join.in(types);
        };
    }

    public static Specification<Crew> hasLicenceTypes(List<LicenceType> licenceTypes) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Crew, LicenceType> join = root.join("licenceTypes", JoinType.LEFT);
            return join.in(licenceTypes);
        };
    }

    public static Specification<Crew> speaks(List<String> langs) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Crew, Language> join = root.join("languages", JoinType.LEFT);
            return join.<String>get("code").in(langs);
        };
    }

    public static Specification<Crew> worksInAreaGroup(List<String> areas) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Crew, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
            return areaGroupsJoin.<String>get("code").in(areas);
        };
    }

    public static Specification<Crew> worksInArea(List<String> areas) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Crew, AreaGroup> areaGroupsJoin = root.join("areaGroups", JoinType.LEFT);
            Join<Crew, Area> areasJoin = areaGroupsJoin.join("areas", JoinType.LEFT);
            return areasJoin.<String>get("code").in(areas);
        };
    }

    public static Specification<Crew> worksInRegionOrLocation(List<String> locations) {
        return (root, query, criteriaBuilder) -> {
            query.distinct(true);
            Join<Crew, Region> regionsJoin = root.join("regions", JoinType.LEFT);
            Join<Region, Location> locationsJoin = regionsJoin.join("locations", JoinType.LEFT);
            return criteriaBuilder.or(
                regionsJoin.<String>get("code").in(locations),
                locationsJoin.<String>get("code").in(locations)
            );
        };
    }
}
