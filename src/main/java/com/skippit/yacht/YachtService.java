package com.skippit.yacht;

import com.querydsl.core.BooleanBuilder;
import com.skippit.availability.ExternalReservationPredicates;
import com.skippit.booking.BookingPredicates;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.PageFilters;
import com.skippit.common.Status;
import com.skippit.location.GeographyService;
import com.skippit.location.Place;
import com.skippit.location.PlaceTree;
import com.skippit.product.BookingManagerSource;
import com.skippit.search.SearchFilters;
import com.skippit.search.SearchProductPredicates;
import com.skippit.settings.SkippitSettings;
import com.skippit.settings.SkippitSettingsService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class YachtService extends AbstractService<Yacht, YachtRepository> {
    @PersistenceContext
    private EntityManager entityManager;

    private final YachtEquipmentAssocRepository yachtEquipmentAssocRepository;
    private final SkippitSettingsService skippitSettingsService;
    private final GeographyService geographyService;

    public YachtService(
            YachtRepository yachtRepository,
            YachtEquipmentAssocRepository yachtEquipmentAssocRepository,
            SkippitSettingsService skippitSettingsService,
            GeographyService geographyService
    ) {
        super(yachtRepository);
        this.yachtEquipmentAssocRepository = yachtEquipmentAssocRepository;
        this.skippitSettingsService = skippitSettingsService;
        this.geographyService = geographyService;
    }

    @Transactional(readOnly = true)
    public Optional<YachtDetailsResponse> findDetails(Long id, Locale locale) {
        PlaceTree tree = geographyService.tree();
        return findById(id)
                .flatMap(yacht -> Optional.ofNullable(yacht.getDeparture())
                        .flatMap(departure -> tree.place(departure.getId()))
                        .filter(tree::isOpenPoint)
                        .map(departure -> YachtDetailsResponse.from(yacht, tree.response(departure, locale))));
    }

    public List<Yacht> findAllByExternalId(List<String> ids) {
        return repo.findAllByExternalSourceIdIn(ids);
    }

    public List<Yacht> findAllActiveFromCompany(BookingManagerSource source, String companyId) {
        return repo.findAllByExternalSourceSourceAndExternalSourceCompanyIdAndStatus(source, companyId, Status.ACTIVE);
    }

    public Yacht save(Yacht yacht) {
        return repo.save(yacht);
    }

    public List<Yacht> saveAll(List<Yacht> yachts) {
        return repo.saveAll(yachts);
    }

    public List<Long> findPublicIds() {
        return repo.findIdsByStatus(Status.ACTIVE);
    }

    public Page<YachtSearchResultResponse> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        if (searchFilters.getFrom() != null && searchFilters.getTo() != null && searchFilters.getFrom().isAfter(searchFilters.getTo())) {
            return Page.empty(pageable);
        }

        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : List.of();

        QYacht yacht = QYacht.yacht;
        BooleanBuilder predicates = new BooleanBuilder();
        predicates.and(yacht.status.eq(Status.ACTIVE));

        List<Long> points = geographyService.tree()
                .openPointsWithin(geographyService.parseOptional(searchFilters.getPlace()).orElse(null))
                .stream()
                .map(Place::getId)
                .toList();
        if (points.isEmpty()) {
            return Page.empty(pageable);
        }
        predicates.and(yacht.departure.id.in(points));

        if (days.isEmpty()) {
            LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
            predicates.and(SearchProductPredicates.isAvailableFrom(yacht._super, today, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
        }
        else {
            predicates.and(SearchProductPredicates.isAvailableForDates(yacht._super, days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
            predicates.and(BookingPredicates.hasNotBookingForDates(yacht._super, days));
            days.forEach(day -> predicates.and(ExternalReservationPredicates.isNotReservedOn(yacht._super, day)));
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
