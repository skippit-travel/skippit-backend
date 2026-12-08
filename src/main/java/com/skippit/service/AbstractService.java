package com.skippit.service;

import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Status;
import com.skippit.repository.AbstractRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional(propagation=Propagation.REQUIRED)
public abstract class AbstractService<T extends BaseModel, R extends AbstractRepository<T>> {
    private final R repo;

    protected AbstractService(R repo) {
        this.repo = repo;
    }

    public R getRepo() {
        return repo;
    }

    public T save(T rec) {
        return repo.save(rec);
    }

    public List<T> save(Iterable<T> recs) {
        return repo.saveAll(recs);
    }

    public void delete(Long id) {
        repo.markDeleted(id);
    }

    public void hardDelete(Long id) {
        repo.deleteById(id);
    }

    public void delete(List<Long> ids) {
        repo.markDeleted(ids);
    }

    public void delete(T rec) {
        repo.markDeleted(rec.getId());
    }

    public void deleteRecords(List<T> recs) {
        repo.markDeleted(recs.stream().map(BaseModel::getId).toList());
    }

    public T findOne(Long id) {
        return repo.findById(id).orElse(null);
    }

    public Optional<T> findById(Long id) {
        return repo.findById(id);
    }

    public Optional<T> findOne(@Nullable Specification<T> specs) {
        return repo.findOne(specs);
    }

    public List<T> findAll() {
        return repo.findAll();
    }

    public List<T> findAllById(Iterable<Long> ids) {
        return repo.findAllById(ids);
    }

    public List<T> findAll(@Nullable Specification<T> var1) {
        return repo.findAll(var1);
    }

    public Page<T> findAll(Pageable var1) {
        return repo.findAll(var1);
    }

    public Page<T> findAll(@Nullable Specification<T> var1, Pageable var2) {
        return repo.findAll(var1, var2);
    }

    public List<T> findAll(@Nullable Specification<T> var1, Sort var2) {
        return repo.findAll(var1, var2);
    }

    public List<T> findAllByStatus(Status status) {
        return repo.findAllByStatus(status);
    }
}
