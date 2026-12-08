package com.skippit.service.general;

import com.skippit.model.general.Tag;
import com.skippit.repository.general.TagRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class TagService extends AbstractService<Tag, TagRepository> {
    public TagService(TagRepository repo) {
        super(repo);
    }
}
