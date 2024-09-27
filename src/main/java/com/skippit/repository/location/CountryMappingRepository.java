package com.skippit.repository.location;

import com.skippit.model.location.CountryMapping;
import com.skippit.model.product.BookingManagerSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CountryMappingRepository extends JpaRepository<CountryMapping, Long>, JpaSpecificationExecutor<CountryMapping> {
    List<CountryMapping> findAllBySource(BookingManagerSource source);
}
