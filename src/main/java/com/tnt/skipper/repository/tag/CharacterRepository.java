package com.tnt.skipper.repository.tag;

import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface CharacterRepository extends AbstractRepository<Character> {
	List<Character> findByIdIn(List<Long> ids);
}
