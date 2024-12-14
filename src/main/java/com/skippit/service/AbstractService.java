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
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Transactional(propagation=Propagation.REQUIRED)
public abstract class AbstractService<T extends BaseModel, R extends AbstractRepository<T>> {

    private final R repo;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    protected AbstractService(R repo) {
        this.repo = repo;
    }

    /**
     *
     * @return R
     */
    public R getRepo() {
        return repo;
    }

    /**
     *
     * @param rec T
     * @return T
     */
    public T save(T rec) {
        return repo.save(rec);
    }

    /**
     *
     * @param recs Iterable<T>
     * @return List<T>
     */
    public List<T> save(Iterable<T> recs) {
        return repo.saveAll(recs);
    }

    /**
     *
     * @param id Long
     */
    public void delete(Long id) {
//        repo.delete(id);
        repo.markDeleted(id);
    }

    /**
     * Permanently deletes an entity with the specified id from the repository.
     *
     * @param id Long - The unique identifier of the entity to be deleted
     */
    public void hardDelete(Long id) {
        repo.deleteById(id);
    }

	/**
	 *
	 * @param ids List<Long>
	 */
	public void delete(List<Long> ids) {
		repo.markDeleted(ids);
	}

    /**
     *
     * @param rec T
     */
    public void delete(T rec) {
//        repo.delete(rec);
        repo.markDeleted(rec.getId());
    }

    /**
     *
     * @param recs List<T>
     */
    public void deleteRecords(List<T> recs) {
//        repo.delete(recs);
        repo.markDeleted(recs.stream().map(BaseModel::getId).toList());
    }

    /**
     * Find one record by id
     *
     * @param id Long
     * @return T
     */
    public T findOne(Long id) {
        return repo.findById(id).orElse(null);
    }

    /**
     *
     * @param specs Specification<T>
     * @return Optional<T>
     */
    public Optional<T> findOne(@Nullable Specification<T> specs) {
        return repo.findOne(specs);
    }

    /**
     * Return all records
     *
     * @return List<T>
     */
    public List<T> findAll() {
        return repo.findAll();
    }

    /**
     * Return all records by ids
     *
     * @param ids Long
     * @return List<T>
     */
    public List<T> findAllById(Iterable<Long> ids) {
        return repo.findAllById(ids);
    }

    /**
     *
     * @param var1 Specification<T>
     * @return List<T>
     */
    public List<T> findAll(@Nullable Specification<T> var1) {
        return repo.findAll(var1);
    }

    /**
     * Returns a paginated list of all entities.
     *
     * @param var1 Pageable
     * @return Page<T>
     */
    public Page<T> findAll(Pageable var1) {
        return repo.findAll(var1);
    }

    /**
     *
     * @param var1 Specification<T>
     * @param var2 Pageable
     * @return Page<T>
     */
    public Page<T> findAll(@Nullable Specification<T> var1, Pageable var2) {
        return repo.findAll(var1, var2);
    }

    /**
     *
     * @param var1 Specification<T>
     * @param var2 Sort
     * @return List<T>
     */
    public List<T> findAll(@Nullable Specification<T> var1, Sort var2) {
        return repo.findAll(var1, var2);
    }

    /**
     *
     * @param status Status
     * @return List<T>
     */
    public List<T> findAllByStatus(Status status) {
        return repo.findAllByStatus(status);
    }
}