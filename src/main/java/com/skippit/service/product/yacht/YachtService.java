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
import com.skippit.model.availability.QAvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.product.yacht.QYacht;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.model.product.yacht.YachtEquipmentAssoc;
import com.skippit.repository.product.yacht.YachtEquipmentAssocRepository;
import com.skippit.repository.product.yacht.YachtRepository;
import com.skippit.service.AbstractService;
import com.skippit.specifications.BookingSpecification;
import com.skippit.specifications.base.BaseModelSpecs;
import com.skippit.specifications.search.SearchProductSpecs;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.product.yacht.TransformYacht;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.RepositoryUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.Querydsl;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service(YachtService.SPRING_KEY)
public class YachtService extends AbstractService<Yacht, YachtRepository> {
    public static final String SPRING_KEY = "com.skippit.service.product.yacht.YachtService";

    @PersistenceContext
    private EntityManager entityManager;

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

    public Page<YachtTeaserDto> search(SearchFilters searchFilters, PageFilters pageFilters, String[] sortArray) {

//        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sortArray));
        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize());
        List<LocalDate> days = (searchFilters.getFrom() != null && searchFilters.getTo() != null)
                ? DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo())
                : Collections.singletonList(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS));

        QYacht yacht = QYacht.yacht;
        BooleanBuilder predicates = new BooleanBuilder();
        predicates.and(yacht.status.eq(Status.ACTIVE));

        if ( !days.isEmpty() ) {
//            predicates.and(AvailabilitySpecification.validateMinMaxDays(yacht.availability, days.size()));
            predicates.and(SearchProductSpecs.isAvailableForDates(yacht._super, days, searchFilters.getPriceFrom(), searchFilters.getPriceTo()));
            predicates.and(BookingSpecification.hasNotBookingForDates(yacht._super, days));
        }

        // Calculate sorting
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

        // Do the query
        JPAQuery<Yacht> query = new JPAQuery<>(entityManager);
        query.select(yacht)
                .from(yacht)
                .where(predicates)
                .orderBy(orderSpecifiers.toArray(new OrderSpecifier[0])) // Add sorting
                .offset(pageable.getOffset()) // Add pagination
                .limit(pageable.getPageSize()); // Add pagination

        Querydsl querydsl = new Querydsl(entityManager, (new PathBuilderFactory()).create(Yacht.class));
        long total = querydsl.applyPagination(pageable, query).fetchCount();

        List<Yacht> resultList = query.fetch();

        List<Long> yachtIds = resultList.stream().map(Yacht::getId).toList();
//        Map<Long, Integer> completedBookings = getCompletedBookingCountsForCrews(yachtIds);
        TransformOptions options = TransformOptions.of("id", "name", "types", "user.photo", "completedTrips", "offer", "insertedAt");

        List<YachtTeaserDto> dtoList = resultList.stream()
                .map(product -> TransformYacht.toTeaser(product, days))
                .toList();

        return new PageImpl<>(dtoList, pageable, total);
    }

    /**
     * Search profile listings
     *
     * @param searchFilters Search filters
     * @param pageFilters Page filters
     * @return The search result
     */
    @Deprecated
    public Page<YachtTeaserDto> searchOld(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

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
                .map(yacht -> TransformYacht.toTeaser(yacht, days));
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
