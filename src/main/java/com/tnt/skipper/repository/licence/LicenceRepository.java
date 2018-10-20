package com.tnt.skipper.repository.licence;

import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface LicenceRepository extends AbstractRepository<Licence> {
	List<Licence> findByIdIn(List<Long> ids);
}
