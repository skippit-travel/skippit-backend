package com.tnt.skipper.service;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.repository.AbstractRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.Nullable;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 *
 * @author TnT
 *
 */
@Transactional(propagation=Propagation.REQUIRED)
public abstract class AbstractService<T extends BaseModel, R extends AbstractRepository<T>> {

    private R repo;

    /**
     * Constructor
     *
     * @param repo
     */
    public AbstractService(R repo) {
        this.repo = repo;
    }

    /**
     *
     * @return
     */
    public R getRepo() {
        return repo;
    };

    /**
     *
     * @param rec
     * @return
     */
    public T save(T rec) {

        if ( rec.getId() == null ) {
            rec.setInsertedAt(LocalDateTime.now());
            rec.setUpdatedAt(LocalDateTime.now());
        }
        else {
            rec.setUpdatedAt(LocalDateTime.now());
        }

        return repo.save(rec);
    }

    /**
     *
     * @param recs
     * @return
     */
    public Iterable<T> save(Iterable<T> recs) {

        recs.forEach(r -> {
            if ( r.getId() == null ) {
                r.setInsertedAt(LocalDateTime.now());
                r.setUpdatedAt(LocalDateTime.now());
            }
            else {
                r.setUpdatedAt(LocalDateTime.now());
            }
        });

        return repo.saveAll(recs);
    }

    /**
     *
     * @param id
     */
    public void delete(Long id) {
//        repo.delete(id);
        repo.markDeleted(id);
    }

	/**
	 *
	 * @param ids
	 */
	public void delete(List<Long> ids) {
		repo.markDeleted(ids);
	}

    /**
     *
     * @param rec
     */
    public void delete(T rec) {
//        repo.delete(rec);
        repo.markDeleted(rec.getId());
    }

    /**
     *
     * @param recs
     */
    public void deleteRecords(List<T> recs) {
//        repo.delete(recs);
        repo.markDeleted(recs.stream().map(BaseModel::getId).collect(Collectors.toList()));
    }

    /**
     * Find one record by id
     *
     * @param id
     * @return
     */
    public T findOne(Long id) {
        return repo.findById(id).orElseGet(null);
    }

    /**
     *
     * @param specs
     * @return
     */
    public Optional<T> findOne(@Nullable Specification<T> specs) {
        return repo.findOne(specs);
    }

    /**
     * Find one record by code
     *
     * @param code
     * @return
     */
    public T findOneByCode(String code) {
        return repo.findOneByCode(code);
    }

    /**
     *
     * @param descr
     * @return
     */
    public T findOneByDescr(String descr) {
        return repo.findOneByDescr(descr);
    }

    /**
     * Return all records
     *
     * @return
     */
    public List<T> findAll() {
        return StreamSupport.stream(repo.findAll().spliterator(), false).collect(Collectors.toList());
    }

    /**
     *
     * @param var1
     * @return
     */
    public List<T> findAll(@Nullable Specification<T> var1) {
        return repo.findAll(var1);
    }

    /**
     *
     * @param var1
     * @param var2
     * @return
     */
    public Page<T> findAll(@Nullable Specification<T> var1, Pageable var2) {
        return repo.findAll(var1, var2);
    }

    /**
     *
     * @param var1
     * @param var2
     * @return
     */
    public List<T> findAll(@Nullable Specification<T> var1, Sort var2) {
        return repo.findAll(var1, var2);
    }

    /**
     * Find all records by code
     *
     * @param code
     * @return
     */
    public List<T> findAllByCode(String code) {
        return repo.findAllByCode(code);
    }

    /**
     *
     * @param descr
     * @return
     */
    public List<T> findAllByDescr(String descr) {
        return repo.findAllByDescr(descr);
    }

    /**
     *
     * @param status
     * @return
     */
    public List<T> findAllByStatus(Status status) {
        return repo.findAllByStatus(status);
    }
}