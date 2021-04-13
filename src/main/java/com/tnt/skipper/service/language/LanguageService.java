package com.tnt.skipper.service.language;

import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.repository.language.LanguageRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author TnT
 */
@Service(LanguageService.SPRING_KEY)
public class LanguageService extends AbstractService<Language, LanguageRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.language.LanguageService";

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
