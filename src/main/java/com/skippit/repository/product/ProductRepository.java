package com.skippit.repository.product;

import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends AbstractRepository<Product>, QuerydslPredicateExecutor<Product> {

    @Query("select p.discriminator from Product p where p.id = :id")
    ProductType getProductType(Long id);
}
