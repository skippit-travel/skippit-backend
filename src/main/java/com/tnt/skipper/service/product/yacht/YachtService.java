package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.dto.product.yacht.YachtTeaserDto;
import com.tnt.skipper.model.product.yacht.*;
import com.tnt.skipper.nausys.util.transform.TransformYacht;
import com.tnt.skipper.repository.product.yacht.*;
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
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.YachtService";

    private final SailTypeRepository sailTypeRepository;
    private final YachtPriceRepository yachtPriceRepository;
    private final YachtSeasonRepository yachtSeasonRepository;
    private final SteeringTypeRepository steeringTypeRepository;
    private final YachtServicePriceRepository yachtServicePriceRepository;
    private final YachtEquipmentAssocRepository yachtEquipmentAssocRepository;
    private final YachtAdditionalEquipmentPriceRepository yachtAdditionalEquipmentPriceRepository;

    /**
     * Constructor
     *
     * @param repo                                    Entity repository extending AbstractRepository
     * @param sailTypeRepository                      SailTypeRepository
     * @param yachtPriceRepository                    YachtSeasonRepository
     * @param yachtSeasonRepository                   YachtSeasonRepository
     * @param steeringTypeRepository                  SteeringTypeRepository
     * @param yachtServicePriceRepository             YachtEquipmentAssocRepository
     * @param yachtEquipmentAssocRepository           YachtEquipmentAssocRepository
     * @param yachtAdditionalEquipmentPriceRepository YachtAdditionalEquipmentPriceRepository
     */
    @Autowired
    protected YachtService(
            YachtRepository repo,
            SailTypeRepository sailTypeRepository,
            YachtPriceRepository yachtPriceRepository,
            YachtSeasonRepository yachtSeasonRepository,
            SteeringTypeRepository steeringTypeRepository,
            YachtServicePriceRepository yachtServicePriceRepository,
            YachtEquipmentAssocRepository yachtEquipmentAssocRepository,
            YachtAdditionalEquipmentPriceRepository yachtAdditionalEquipmentPriceRepository
    ) {
        super(repo);
        this.sailTypeRepository = sailTypeRepository;
        this.yachtPriceRepository = yachtPriceRepository;
        this.yachtSeasonRepository = yachtSeasonRepository;
        this.steeringTypeRepository = steeringTypeRepository;
        this.yachtServicePriceRepository = yachtServicePriceRepository;
        this.yachtEquipmentAssocRepository = yachtEquipmentAssocRepository;
        this.yachtAdditionalEquipmentPriceRepository = yachtAdditionalEquipmentPriceRepository;
    }

    public List<Yacht> saveYachts(List<Yacht> yachts) {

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

        return getRepo().saveAll(
            yachts.stream()
                .map(fetchSailTypeReference)
                .map(fetchSteeringTypeReference)
                .toList()
        );
    }

    public List<YachtEquipmentAssoc> saveEquipment(List<YachtEquipmentAssoc> equipmentAssocs) {
        return yachtEquipmentAssocRepository.saveAll(equipmentAssocs);
    }

    public List<YachtSeason> saveSeasons(List<YachtSeason> seasons) {
        return yachtSeasonRepository.saveAll(seasons);
    }

    public List<YachtPrice> savePrices(List<YachtPrice> prices) {
        return yachtPriceRepository.saveAll(prices);
    }

    public List<YachtServicePrice> saveServices(List<YachtServicePrice> services) {
        return yachtServicePriceRepository.saveAll(services);
    }

    public List<YachtAdditionalEquipmentPrice> saveAdditionalEquipment(List<YachtAdditionalEquipmentPrice> additionalEquipments) {
        return yachtAdditionalEquipmentPriceRepository.saveAll(additionalEquipments);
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
