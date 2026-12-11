package com.skippit.reference;

import com.skippit.common.AbstractService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class TagService extends AbstractService<Tag, TagRepository> {
    public TagService(TagRepository repo) {
        super(repo);
    }

    @Override
    public Tag save(Tag tag) {
        refuseTakenTitle(tag);
        return super.save(tag);
    }

    @Override
    public Tag update(Tag tag) {
        refuseTakenTitle(tag);
        return super.update(tag);
    }

    private void refuseTakenTitle(Tag tag) {
        Optional.ofNullable(tag.getTitle())
                .flatMap(repo::findOneByTitle)
                .filter(other -> !other.getId().equals(tag.getId()))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT);
                });
    }
}
