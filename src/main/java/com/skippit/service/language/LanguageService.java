package com.skippit.service.language;

import com.skippit.model.language.Language;
import com.skippit.repository.language.LanguageRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author TnT
 */
@Service(LanguageService.SPRING_KEY)
public class LanguageService extends AbstractService<Language, LanguageRepository> {
    public static final String SPRING_KEY = "com.skippit.service.language.LanguageService";

    /**
     * Constructor
     *
     * @param repo LanguageRepository
     */
    @Autowired
    public LanguageService(LanguageRepository repo) {
        super(repo);
    }

    /**
     * Get Languages by ids
     *
     * @param ids
     * @return
     */
    public List<Language> findByIdIn(List<Long> ids) {
        return getRepo().findByIdIn(ids);
    }
}
