package com.tnt.skipper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Abstract Repository interface for implementing Spring Data JPA.
 * Every model's repository interface should implement this.
 *
 * @author TnT
 *
 * @param <T>
 */
@NoRepositoryBean
public interface AbstractGenericRepository<T> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
}