package com.skippit.repository.area;

import com.skippit.model.area.AreaGroup;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface AreaGroupRepository extends AbstractRepository<AreaGroup> {
    List<AreaGroup> findByIdIn(List<Long> ids);
}
