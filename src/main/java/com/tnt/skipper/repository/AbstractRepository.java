package com.tnt.skipper.repository;

import com.tnt.skipper.model.BaseModel;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;

/**
 * Abstract Repository interface for implementing Spring Data JPA.
 * Every model's repository interface should implement this.
 *
 * @author TnT
 *
 * @param <T>
 */
@NoRepositoryBean
public interface AbstractRepository<T extends BaseModel> extends CrudRepository<T, Long> {

    T findOneByCode(String code);
    T findOneByDescr(String descr);
    List<T> findAllByCode(String code);
    List<T> findAllByDescr(String descr);
    List<T> findAll(Sort sort);
}