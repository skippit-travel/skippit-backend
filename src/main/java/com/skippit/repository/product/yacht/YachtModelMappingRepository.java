package com.skippit.repository.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.YachtModelMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface YachtModelMappingRepository extends JpaRepository<YachtModelMapping, Long>, JpaSpecificationExecutor<YachtModelMapping> {
    List<YachtModelMapping> findAllBySource(BookingManagerSource source);
}
