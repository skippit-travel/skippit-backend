package com.skippit.repository.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.SailTypeMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SailTypeMappingRepository extends JpaRepository<SailTypeMapping, Long>, JpaSpecificationExecutor<SailTypeMapping> {
    List<SailTypeMapping> findAllBySource(BookingManagerSource source);
}
