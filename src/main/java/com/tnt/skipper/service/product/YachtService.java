package com.tnt.skipper.service.product;

import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.dto.product.yacht.YachtTeaserDto;
import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.model.product.YachtEquipmentAssoc;
import com.tnt.skipper.nausys.util.transform.TransformYacht;
import com.tnt.skipper.repository.product.*;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.specifications.base.BaseModelSpecs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

@Service(YachtService.SPRING_KEY)
public class YachtService extends AbstractService<Yacht, YachtRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.YachtService";

    private final SeasonRepository seasonRepository;
    private final SailTypeRepository sailTypeRepository;
    private final LocationRepository locationRepository;
    private final EquipmentRepository equipmentRepository;
    private final YachtModelRepository yachtModelRepository;
    private final CharterBaseRepository charterBaseRepository;
    private final SteeringTypeRepository steeringTypeRepository;
    private final CharterCompanyRepository charterCompanyRepository;
    private final YachtEquipmentAssocRepository yachtEquipmentAssocRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param seasonRepository SeasonRepository
     * @param sailTypeRepository SailTypeRepository
     * @param locationRepository LocationRepository
     * @param equipmentRepository EquipmentRepository
     * @param yachtModelRepository YachtModelRepository
     * @param charterBaseRepository CharterBaseRepository
     * @param steeringTypeRepository SteeringTypeRepository
     * @param charterCompanyRepository CharterCompanyRepository
     * @param yachtEquipmentAssocRepository YachtEquipmentAssocRepository
     */
    @Autowired
    protected YachtService(
            YachtRepository repo,
            SeasonRepository seasonRepository,
            SailTypeRepository sailTypeRepository,
            LocationRepository locationRepository,
            EquipmentRepository equipmentRepository,
            YachtModelRepository yachtModelRepository,
            CharterBaseRepository charterBaseRepository,
            SteeringTypeRepository steeringTypeRepository,
            CharterCompanyRepository charterCompanyRepository,
            YachtEquipmentAssocRepository yachtEquipmentAssocRepository
    ) {
        super(repo);
        this.seasonRepository = seasonRepository;
        this.sailTypeRepository = sailTypeRepository;
        this.locationRepository = locationRepository;
        this.equipmentRepository = equipmentRepository;
        this.yachtModelRepository = yachtModelRepository;
        this.charterBaseRepository = charterBaseRepository;
        this.steeringTypeRepository = steeringTypeRepository;
        this.charterCompanyRepository = charterCompanyRepository;
        this.yachtEquipmentAssocRepository = yachtEquipmentAssocRepository;
    }

    public List<Yacht> saveYachts(List<Yacht> yachts) {

        UnaryOperator<Yacht> fetchCompanyReference = (Yacht yacht) -> yacht.toBuilder()
            .company(yacht.getCompany().getId() != null
                ? charterCompanyRepository.getReferenceById(yacht.getCompany().getId())
                : null
            ).build();

        UnaryOperator<Yacht> fetchBaseReference = yacht -> yacht.toBuilder()
            .base(yacht.getBase().getId() != null
                ? charterBaseRepository.getReferenceById(yacht.getBase().getId())
                : null
            ).build();

        UnaryOperator<Yacht> fetchSailTypeReference = yacht -> yacht.toBuilder()
            .sailType(yacht.getSailType().getId() != null
                ? sailTypeRepository.getReferenceById(yacht.getSailType().getId())
                : null
            ).build();

        UnaryOperator<Yacht> fetchSteeringTypeReference = yacht -> yacht.toBuilder()
            .steeringType(yacht.getSteeringType().getId() != null
                ? steeringTypeRepository.getReferenceById(yacht.getSteeringType().getId())
                : null
            ).build();

        UnaryOperator<Yacht> fetchReferences = yacht -> yacht.toBuilder()
            .location(locationRepository.getReferenceById(yacht.getLocation().getId()))
            .model(yachtModelRepository.getReferenceById(yacht.getModel().getId()))
            .build();

        UnaryOperator<Yacht> fetchSeasonReferences = yacht -> yacht.toBuilder()
            .seasonSpecificData(
                yacht.getSeasonSpecificData().stream()
                    .map(season -> season.toBuilder()
                        .season(seasonRepository.getReferenceById(season.getSeason().getId()))
                        .base(charterBaseRepository.getReferenceById(season.getBase().getId()))
                        .location(locationRepository.getReferenceById(season.getLocation().getId()))
                        .build()
                    )
                    .toList()
            )
            .build();

        return getRepo().saveAll(
            yachts.stream()
                .map(fetchCompanyReference)
                .map(fetchBaseReference)
                .map(fetchSailTypeReference)
                .map(fetchSteeringTypeReference)
                .map(fetchReferences)
                .map(fetchSeasonReferences)
                .toList()
        );
    }

    public List<YachtEquipmentAssoc> saveEquipment(List<YachtEquipmentAssoc> equipmentAssocs) {
        return yachtEquipmentAssocRepository.saveAll(
            equipmentAssocs.stream()
                .map(assoc -> assoc.toBuilder()
                        .yacht(getRepo().getReferenceById(assoc.getYacht().getId()))
                        .equipment(equipmentRepository.getReferenceById(assoc.getEquipment().getId()))
                        .build()
                )
                .toList()
        );
    }

    /**
     * Search profile listings
     *
     * @param searchFilters Search filters
     * @param pageFilters Page filters
     * @return The search result
     */
    public Page<YachtTeaserDto> search(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

        List<Sort.Order> orders = Arrays.stream(Optional.ofNullable(sort).orElse(new String[] {}))
                .map(_sort -> _sort.split(":"))
                .map(_sort -> new Sort.Order(Sort.Direction.valueOf(_sort[1]), _sort[0]))
                .toList();

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), Sort.by(orders));
        Specification<Yacht> specs = Specification.where(BaseModelSpecs.isActive());

        return getRepo()
                .findAll(specs, pageable)
                .map(TransformYacht::toTeaser);
    }
}
