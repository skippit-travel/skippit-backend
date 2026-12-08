package com.skippit.service.product;

import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import com.skippit.repository.product.ProductRepository;
import com.skippit.service.AbstractService;
import com.skippit.specifications.base.BaseModelSpecs;
import com.skippit.specifications.search.SearchProductSpecs;
import com.skippit.utils.ListUtils;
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
        return getRepo().getProductType(id);
    }

    public boolean isProductAvailable(Long productId, List<LocalDate> days) {
        if (ListUtils.isEmpty(days)) return false;
        var specs = getAvailableProductSpecifications(productId, days);
        return getRepo().exists(specs);
    }

    public boolean isSelf(Long productId, Long userId) {
        Specification<Product> specs = Specification.where(BaseModelSpecs.<Product>isActive())
                .and(SearchProductSpecs.id(productId))
                .and(SearchProductSpecs.user(userId));
        return getRepo().exists(specs);
    }

    public Product getAvailableProductForDates(Long productId, List<LocalDate> days) {
        if (ListUtils.isEmpty(days)) return null;
        var specs = getAvailableProductSpecifications(productId, days);
        return getRepo().findOne(specs).orElse(null);
    }

    private Specification<Product> getAvailableProductSpecifications(Long productId, List<LocalDate> days) {
        return Specification.<Product>where(BaseModelSpecs.isActive())
            .and(BaseModelSpecs.withId(productId))
            .and(SearchProductSpecs.validateMinMaxDays(days.size()))
            .and(SearchProductSpecs.isAvailableForDates(days, null, null))
            .and(SearchProductSpecs.hasNotBookingForDates(days));
    }
}
