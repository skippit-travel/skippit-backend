package com.tnt.skipper.repository.location;

import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface WorkingAreaRepository extends AbstractRepository<WorkingArea> {
	List<WorkingArea> findByIdIn(List<Long> ids);
}
