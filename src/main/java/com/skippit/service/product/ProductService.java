package com.skippit.service.product;

import com.skippit.model.product.Product;
import com.skippit.repository.product.ProductRepository;
import com.skippit.service.AbstractService;
import com.skippit.specifications.base.BaseModelSpecs;
import com.skippit.specifications.search.SearchProductSpecs;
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
     *
     * @param productId Product id to fetch
     * @param days Days to check availability
     * @return Product
     */
    public Product getAvailableProductForDates(Long productId, List<LocalDate> days) {

        Specification<Product> specs = Specification
                .where(BaseModelSpecs.<Product>isActive())
                .and(BaseModelSpecs.withId(productId))
                .and(SearchProductSpecs.isAvailableForDates(days));

        return getRepo().findOne(specs).orElse(null);
    }
}
