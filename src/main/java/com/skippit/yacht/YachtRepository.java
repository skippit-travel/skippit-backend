package com.skippit.yacht;

import com.skippit.common.AbstractRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface YachtRepository extends AbstractRepository<Yacht>, QuerydslPredicateExecutor<Yacht> {
    List<Yacht> findAllByExternalSourceIdIn(List<String> ids);
}
