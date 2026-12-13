package com.skippit.product;

import com.querydsl.jpa.impl.JPAQuery;
import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import com.skippit.common.Trip;
import com.skippit.search.SearchProductPredicates;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class ProductService extends AbstractService<Product, ProductRepository> {
    @PersistenceContext
    private EntityManager entityManager;

    public ProductService(ProductRepository repo) {
        super(repo);
    }

    public ProductType getType(Long id) {
        return repo.getProductType(id);
    }

    public void requireCrew(Long id) {
        ProductType type = getType(id);
        if (type == null || type == ProductType.YACHT) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    public void lockForBooking(Long productId) {
        repo.lockById(productId);
    }

    public boolean isProductAvailable(Long productId, Trip trip) {
        return findAvailable(productId, trip).isPresent();
    }

    public boolean isPricedFor(Long productId, Trip trip) {
        QProduct product = QProduct.product;
        return new JPAQuery<>(entityManager)
                .select(product.id)
                .from(product)
                .where(product.id.eq(productId), SearchProductPredicates.availableFor(product, trip))
                .fetchFirst() != null;
    }

    public boolean isSelf(Long productId, Long userId) {
        QProduct product = QProduct.product;
        return new JPAQuery<>(entityManager)
                .select(product.id)
                .from(product)
                .where(product.id.eq(productId), product.status.eq(Status.ACTIVE), product.user.id.eq(userId))
                .fetchFirst() != null;
    }

    public Optional<Product> findAvailable(Long productId, Trip trip) {
        QProduct product = QProduct.product;
        return Optional.ofNullable(new JPAQuery<>(entityManager)
                .select(product)
                .from(product)
                .where(product.id.eq(productId), product.status.eq(Status.ACTIVE), SearchProductPredicates.availableFor(product, trip))
                .fetchFirst());
    }
}
