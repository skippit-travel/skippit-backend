package com.skippit.repository.product.yacht;

import com.skippit.model.product.yacht.Yacht;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface YachtRepository extends AbstractRepository<Yacht>, QuerydslPredicateExecutor<Yacht> {
    List<Yacht> findAllByExternalSourceIdIn(List<String> ids);
}
