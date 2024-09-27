package com.skippit.repository.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.SteeringTypeMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SteeringTypeMappingRepository extends JpaRepository<SteeringTypeMapping, Long>, JpaSpecificationExecutor<SteeringTypeMapping> {
    List<SteeringTypeMapping> findAllBySource(BookingManagerSource source);
}
