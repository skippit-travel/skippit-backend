package com.skippit.reference;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class LanguageService extends AbstractService<Language, LanguageRepository> {
    public LanguageService(LanguageRepository repo) {
        super(repo);
    }
}
