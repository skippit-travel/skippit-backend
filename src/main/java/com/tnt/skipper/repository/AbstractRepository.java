package com.tnt.skipper.repository;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.base.Status;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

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
public interface AbstractRepository<T extends BaseModel> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {

    List<T> findAll(Sort sort);
    List<T> findAllByStatus(Status status);

    @Modifying
    @Query("UPDATE #{#entityName} set status = :status WHERE id = :id")
    void updateStatus(@Param("id") Long id, @Param("status") Status status);

    @Modifying
    @Query("UPDATE #{#entityName} set status = com.tnt.skipper.model.base.Status.DELETED WHERE id = :id")
    void markDeleted(@Param("id") Long id);

    @Modifying
    @Query("UPDATE #{#entityName} set status = com.tnt.skipper.model.base.Status.DELETED WHERE id IN (:ids)")
    void markDeleted(@Param("ids") List<Long> ids);
}