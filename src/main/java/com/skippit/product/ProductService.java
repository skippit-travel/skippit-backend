package com.skippit.product;

import com.skippit.common.AbstractService;
import com.skippit.common.BaseModelSpecs;
import com.skippit.common.ListUtils;
import com.skippit.search.SearchProductSpecs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProductService extends AbstractService<Product, ProductRepository> {
    public ProductService(ProductRepository repo) {
        super(repo);
    }

    public ProductType getType(Long id) {
        return repo.getProductType(id);
    }

    public void lockForBooking(Long productId) {
        repo.lockById(productId);
    }

    public boolean isProductAvailable(Long productId, List<LocalDate> days) {
        if (ListUtils.isEmpty(days)) return false;
        var specs = getAvailableProductSpecifications(productId, days);
        return repo.exists(specs);
    }

    public boolean isSelf(Long productId, Long userId) {
        Specification<Product> specs = BaseModelSpecs.<Product>isActive()
                .and(SearchProductSpecs.id(productId))
                .and(SearchProductSpecs.user(userId));
        return repo.exists(specs);
    }

    public Product getAvailableProductForDates(Long productId, List<LocalDate> days) {
        if (ListUtils.isEmpty(days)) return null;
        var specs = getAvailableProductSpecifications(productId, days);
        return repo.findOne(specs).orElse(null);
    }

    private Specification<Product> getAvailableProductSpecifications(Long productId, List<LocalDate> days) {
        return BaseModelSpecs.<Product>isActive()
            .and(BaseModelSpecs.withId(productId))
            .and(SearchProductSpecs.validateMinMaxDays(days.size()))
            .and(SearchProductSpecs.isAvailableForDates(days, null, null))
            .and(SearchProductSpecs.hasNotBookingForDates(days));
    }
}
