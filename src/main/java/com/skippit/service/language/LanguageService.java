package com.skippit.service.language;

import com.skippit.model.language.Language;
import com.skippit.repository.language.LanguageRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class LanguageService extends AbstractService<Language, LanguageRepository> {
    public LanguageService(LanguageRepository repo) {
        super(repo);
    }
}
