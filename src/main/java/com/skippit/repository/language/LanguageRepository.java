package com.skippit.repository.language;

import com.skippit.model.language.Language;
import com.skippit.repository.AbstractRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author TnT
 */
@Repository
public interface LanguageRepository extends AbstractRepository<Language> {
    List<Language> findByIdIn(List<Long> ids);
}
