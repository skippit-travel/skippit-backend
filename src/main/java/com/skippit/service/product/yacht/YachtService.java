package com.skippit.service.product.yacht;

import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.yacht.YachtTeaserDto;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.model.product.yacht.YachtEquipmentAssoc;
import com.skippit.repository.product.yacht.YachtEquipmentAssocRepository;
import com.skippit.repository.product.yacht.YachtRepository;
import com.skippit.service.AbstractService;
import com.skippit.specifications.base.BaseModelSpecs;
import com.skippit.specifications.search.SearchProductSpecs;
import com.skippit.transform.product.yacht.TransformYacht;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.RepositoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class YachtService extends AbstractService<Yacht, YachtRepository> {

    private final YachtEquipmentAssocRepository yachtEquipmentAssocRepository;

    /**
     * Constructor
     *
     * @param yachtRepository YachtRepository
     * @param yachtEquipmentAssocRepository YachtEquipmentAssocRepository
     */
    @Autowired
    public YachtService(YachtRepository yachtRepository, YachtEquipmentAssocRepository yachtEquipmentAssocRepository) {
        super(yachtRepository);
        this.yachtEquipmentAssocRepository = yachtEquipmentAssocRepository;
    }

    public List<Yacht> findAllByExternalId(List<String> ids) {
        return getRepo().findAllByExternalSourceIdIn(ids);
    }

    public Yacht save(Yacht yacht) {
        return getRepo().save(yacht);
    }

    public List<Yacht> saveAll(List<Yacht> yachts) {
        return getRepo().saveAll(yachts);
    }

    /**
     * Search profile listings
     *
     * @param searchFilters Search filters
     * @param pageFilters Page filters
     * @return The search result
     */
    public Page<YachtTeaserDto> search(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        Specification<Yacht> specs = Specification.where(BaseModelSpecs.isActive());
        if ( !days.isEmpty() ) {
            specs = specs
                    .and(SearchProductSpecs.validateMinMaxDays(days.size()))
                    .and(SearchProductSpecs.isAvailableForDates(days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()))
                    .and(SearchProductSpecs.hasNotBookingForDates(days));
        }

        return getRepo()
                .findAll(specs, pageable)
                .map(TransformYacht::toTeaser);
    }

    /**
     * Find equipment by yacht IDs
     *
     * @param yachtIds List<Long> - List of yacht IDs to find equipment for
     * @return Map<Long, List<Equipment>> - Map yacht IDs to equipment
     */
    public Map<Long, List<YachtEquipmentAssoc>> getEquipmentForYachtIds(List<Long> yachtIds) {
        return yachtEquipmentAssocRepository.findAllByYachtIdIn(yachtIds)
            .stream()
            .collect(Collectors.groupingBy(
                yachtEquipmentAssoc -> yachtEquipmentAssoc.getYacht().getId(),
                Collectors.toList()
            ));
    }

    /**
     * Save equipment
     *
     * @param equipment List<YachtEquipmentAssoc> - List of equipment to save
     * @return List<YachtEquipmentAssoc> - List of saved equipment
     */
    public List<YachtEquipmentAssoc> saveEquipment(List<YachtEquipmentAssoc> equipment) {
        return yachtEquipmentAssocRepository.saveAll(equipment);
    }

    /**
     * Delete equipment
     *
     * @param equipment List<YachtEquipmentAssoc> - List of equipment to delete
     */
    public void deleteEquipment(List<YachtEquipmentAssoc> equipment) {
        yachtEquipmentAssocRepository.deleteAll(equipment);
    }
}
