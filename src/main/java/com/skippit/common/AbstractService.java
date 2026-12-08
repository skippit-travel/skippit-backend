package com.skippit.common;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Transactional(propagation=Propagation.REQUIRED)
public abstract class AbstractService<T extends BaseModel, R extends AbstractRepository<T>> {
    protected final R repo;

    protected AbstractService(R repo) {
        this.repo = repo;
    }

    public T save(T rec) {
        return repo.save(rec);
    }

    public List<T> save(Iterable<T> recs) {
        return repo.saveAll(recs);
    }

    public T update(T rec) {
        if (!repo.existsById(rec.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return repo.save(rec);
    }

    public void softDelete(Long id) {
        repo.markDeleted(id);
    }

    public void hardDelete(Long id) {
        repo.deleteById(id);
    }

    public Optional<T> findById(Long id) {
        return repo.findById(id);
    }

    public List<T> findAll() {
        return repo.findAll();
    }

    public Page<T> findAll(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public List<T> findAllByStatus(Status status) {
        return repo.findAllByStatus(status);
    }
}
