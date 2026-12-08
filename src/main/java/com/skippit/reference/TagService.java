package com.skippit.reference;

import com.skippit.common.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class TagService extends AbstractService<Tag, TagRepository> {
    public TagService(TagRepository repo) {
        super(repo);
    }
}
