package com.skippit.service.product.yacht;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.SubQueryExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.PathBuilderFactory;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.filters.SearchFilters;
import com.skippit.dto.product.yacht.YachtTeaserDto;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.model.availability.QAvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.product.yacht.QYacht;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.model.product.yacht.YachtEquipmentAssoc;
import com.skippit.repository.product.yacht.YachtEquipmentAssocRepository;
import com.skippit.repository.product.yacht.YachtRepository;
import com.skippit.service.AbstractService;
import com.skippit.service.admin.SkippitSettingsService;
import com.skippit.specifications.BookingSpecification;
import com.skippit.specifications.search.SearchProductSpecs;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.product.yacht.TransformYacht;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.Querydsl;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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

    public List<Yacht> findAllByExternalId(List<String> ids) {
        return getRepo().findAllByExternalSourceIdIn(ids);
    }

    public Yacht save(Yacht yacht) {
        return getRepo().save(yacht);
    }

    public List<Yacht> saveAll(List<Yacht> yachts) {
        return getRepo().saveAll(yachts);
    }

    public Page<YachtTeaserDto> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        QYacht yacht = QYacht.yacht;
        BooleanBuilder predicates = new BooleanBuilder();
        predicates.and(yacht.status.eq(Status.ACTIVE));

        if ( !days.isEmpty() ) {
            predicates.and(SearchProductSpecs.isAvailableForDates(yacht._super, days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
            predicates.and(BookingSpecification.hasNotBookingForDates(yacht._super, days));
        }

        List<OrderSpecifier<?>> orderSpecifiers = new ArrayList<>();
        for (String sort : sortArray) {
            String[] parts = sort.split(":");

            String property = parts[0].trim();
            Order direction = parts.length > 1 && parts[1].trim().equalsIgnoreCase("ASC") ? Order.ASC : Order.DESC;

            if (property.equals("insertedAt")) {
                orderSpecifiers.add(new OrderSpecifier<>(direction, yacht.insertedAt));
            }
            else if (property.equals("price")) {
                QAvailabilityDate qAvailabilityDate = QAvailabilityDate.availabilityDate;

                BooleanBuilder wherePredicates = new BooleanBuilder();
                wherePredicates.and(qAvailabilityDate.availability.product.id.eq(yacht.id));
                wherePredicates.and(
                        days.stream()
                                .map(qAvailabilityDate.date::eq)
                                .reduce(new BooleanBuilder(), BooleanBuilder::or, BooleanBuilder::or)
                );

                SubQueryExpression<Integer> totalPriceSubquery = JPAExpressions
                        .select(qAvailabilityDate.amount.sum())
                        .from(qAvailabilityDate)
                        .where(wherePredicates);

                orderSpecifiers.add(new OrderSpecifier<>(
                        direction,
                        Expressions.numberTemplate(Integer.class, "({0})", totalPriceSubquery),
                        OrderSpecifier.NullHandling.NullsLast
                ));
            }
        }

        JPAQuery<Yacht> query = new JPAQuery<>(entityManager);
        query.select(yacht)
                .from(yacht)
                .where(predicates)
                .orderBy(orderSpecifiers.toArray(new OrderSpecifier[0]))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize());

        Querydsl querydsl = new Querydsl(entityManager, (new PathBuilderFactory()).create(Yacht.class));
        long total = querydsl.applyPagination(pageable, query).fetchCount();

        List<Yacht> resultList = query.fetch();

        List<Long> yachtIds = resultList.stream().map(Yacht::getId).toList();
        TransformOptions options = TransformOptions.of("id", "name", "types", "user.photo", "completedTrips", "offer", "insertedAt");

        SkippitSettings settings = skippitSettingsService.settings();
        List<YachtTeaserDto> dtoList = resultList.stream()
                .map(product -> TransformYacht.toTeaser(product, days, settings))
                .toList();

        return new PageImpl<>(dtoList, pageable, total);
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
