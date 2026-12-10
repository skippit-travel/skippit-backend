package com.skippit.product;

import com.skippit.common.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends AbstractRepository<Product>, QuerydslPredicateExecutor<Product> {
    @Query("select p.discriminator from Product p where p.id = :id")
    ProductType getProductType(Long id);

    @Query(value = "select id from skp_product where id = :id for no key update", nativeQuery = true)
    Optional<Long> lockById(Long id);
}
