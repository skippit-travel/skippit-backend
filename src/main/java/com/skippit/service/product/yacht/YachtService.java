package com.skippit.service.product.yacht;

import com.querydsl.core.BooleanBuilder;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.yacht.YachtDetailsResponse;
import com.skippit.dto.product.yacht.YachtSearchResultResponse;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.model.base.Status;
import com.skippit.model.product.yacht.QYacht;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.model.product.yacht.YachtEquipmentAssoc;
import com.skippit.predicates.BookingPredicates;
import com.skippit.predicates.SearchProductPredicates;
import com.skippit.repository.product.yacht.YachtEquipmentAssocRepository;
import com.skippit.repository.product.yacht.YachtRepository;
import com.skippit.service.AbstractService;
import com.skippit.service.admin.SkippitSettingsService;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class YachtService extends AbstractService<Yacht, YachtRepository> {
    @PersistenceContext
    private EntityManager entityManager;

    private final YachtEquipmentAssocRepository yachtEquipmentAssocRepository;
    private final SkippitSettingsService skippitSettingsService;

    public YachtService(YachtRepository yachtRepository, YachtEquipmentAssocRepository yachtEquipmentAssocRepository, SkippitSettingsService skippitSettingsService) {
        super(yachtRepository);
        this.yachtEquipmentAssocRepository = yachtEquipmentAssocRepository;
        this.skippitSettingsService = skippitSettingsService;
    }

    @Transactional(readOnly = true)
    public Optional<YachtDetailsResponse> findDetails(Long id) {
        return findById(id).map(YachtDetailsResponse::from);
    }

    public List<Yacht> findAllByExternalId(List<String> ids) {
        return repo.findAllByExternalSourceIdIn(ids);
    }

    public Yacht save(Yacht yacht) {
        return repo.save(yacht);
    }

    public List<Yacht> saveAll(List<Yacht> yachts) {
        return repo.saveAll(yachts);
    }

    public Page<YachtSearchResultResponse> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        QYacht yacht = QYacht.yacht;
        BooleanBuilder predicates = new BooleanBuilder();
        predicates.and(yacht.status.eq(Status.ACTIVE));

        if ( !days.isEmpty() ) {
            predicates.and(SearchProductPredicates.isAvailableForDates(yacht._super, days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
            predicates.and(BookingPredicates.hasNotBookingForDates(yacht._super, days));
        }

        Page<Yacht> page = SearchProductPredicates.fetchPage(
                entityManager, yacht, predicates, SearchProductPredicates.orderBy(yacht._super, sortArray, days), pageable);

        SkippitSettings settings = skippitSettingsService.settings();
        return page.map(product -> YachtSearchResultResponse.from(product, days, settings));
    }

    public Map<Long, List<YachtEquipmentAssoc>> getEquipmentForYachtIds(List<Long> yachtIds) {
        return yachtEquipmentAssocRepository.findAllByYachtIdIn(yachtIds)
            .stream()
            .collect(Collectors.groupingBy(
                yachtEquipmentAssoc -> yachtEquipmentAssoc.getYacht().getId(),
                Collectors.toList()
            ));
    }

    public List<YachtEquipmentAssoc> saveEquipment(List<YachtEquipmentAssoc> equipment) {
        return yachtEquipmentAssocRepository.saveAll(equipment);
    }

    public void deleteEquipment(List<YachtEquipmentAssoc> equipment) {
        yachtEquipmentAssocRepository.deleteAll(equipment);
    }
}
