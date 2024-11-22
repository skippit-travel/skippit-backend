package com.skippit.repository.product;

import com.skippit.model.product.Product;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends AbstractRepository<Product> {
}
