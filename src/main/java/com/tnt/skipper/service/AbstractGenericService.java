package com.tnt.skipper.service;

import com.tnt.skipper.repository.AbstractGenericRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Transactional(propagation=Propagation.REQUIRED)
public abstract class AbstractGenericService<T, R extends AbstractGenericRepository<T>> {

    private final R repo;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    protected AbstractGenericService(R repo) {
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
        repo.deleteById(id);
    }

	/**
	 *
	 * @param ids List<Long>
	 */
	public void delete(List<Long> ids) {
        repo.deleteAllById(ids);
	}

    /**
     *
     * @param rec T
     */
    public void delete(T rec) {
        repo.delete(rec);
    }

    /**
     *
     * @param recs List<T>
     */
    public void deleteRecords(List<T> recs) {
        repo.deleteAll(recs);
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
}