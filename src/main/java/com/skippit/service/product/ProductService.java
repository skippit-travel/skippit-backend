package com.skippit.service.product;

import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import com.skippit.repository.product.ProductRepository;
import com.skippit.service.AbstractService;
import com.skippit.specifications.base.BaseModelSpecs;
import com.skippit.specifications.search.SearchProductSpecs;
import com.skippit.utils.ListUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service(ProductService.SPRING_KEY)
public class ProductService extends AbstractService<Product, ProductRepository> {
    public static final String SPRING_KEY = "com.skippit.service.product.ProductService";

    /**
     * Constructor
     *
     * @param repo ProductRepository
     */
    @Autowired
    public ProductService(ProductRepository repo) {
        super(repo);
    }

    /**
     * Retrieves the product type associated with the specified product ID.
     *
     * @param id Long - the ID of the product for which the type is to be retrieved
     * @return ProductType
     */
    public ProductType getType(Long id) {
        return getRepo().getProductType(id);
    }

    /**
     * Checks if a product is available for the provided dates.
     *
     * @param productId Long - the ID of the product to check for availability
     * @param days List<LocalDate> - the list of dates to check the availability of the product
     * @return boolean
     */
    public boolean isProductAvailable(Long productId, List<LocalDate> days) {
        if (ListUtils.isEmpty(days)) return false;
        var specs = getAvailableProductSpecifications(productId, days);
        return getRepo().exists(specs);
    }

    /**
     * Checks if the specified product is associated with the given user.
     *
     * @param productId Long - the ID of the product to check
     * @param userId Long - the ID of the user to check
     * @return boolean
     */
    public boolean isSelf(Long productId, Long userId) {
        Specification<Product> specs = Specification.where(BaseModelSpecs.<Product>isActive())
                .and(SearchProductSpecs.id(productId))
                .and(SearchProductSpecs.user(userId));
        return getRepo().exists(specs);
    }

    /**
     *
     * @param productId Product id to fetch
     * @param days Days to check availability
     * @return Product
     */
    public Product getAvailableProductForDates(Long productId, List<LocalDate> days) {
        if (ListUtils.isEmpty(days)) return null;
        var specs = getAvailableProductSpecifications(productId, days);
        return getRepo().findOne(specs).orElse(null);
    }

    /**
     * Generates the specification criteria to fetch available product entities
     * based on the provided product ID and list of dates. This specification
     * ensures that the product is active, matches the given ID, and is
     * available for all specified dates without any conflicting bookings.
     *
     * @param productId Long - the ID of the product for which availability specifications are to be generated
     * @param days List<LocalDate> - a list of dates for which the product's availability is to be checked
     * @return Specification<Product>
     */
    private Specification<Product> getAvailableProductSpecifications(Long productId, List<LocalDate> days) {
        return Specification.<Product>where(BaseModelSpecs.isActive())
            .and(BaseModelSpecs.withId(productId))
            .and(SearchProductSpecs.validateMinMaxDays(days.size()))
            .and(SearchProductSpecs.isAvailableForDates(days, null, null))
            .and(SearchProductSpecs.hasNotBookingForDates(days));
    }
}
