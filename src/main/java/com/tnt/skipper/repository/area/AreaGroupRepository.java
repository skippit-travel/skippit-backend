package com.tnt.skipper.repository.area;

import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.repository.AbstractRepository;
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
