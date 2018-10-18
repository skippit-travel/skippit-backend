package com.tnt.skipper.repository.language;

import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Repository
public interface LanguageRepository extends AbstractRepository<Language> {
    List<Language> findByIdIn(List<Long> ids);
}
