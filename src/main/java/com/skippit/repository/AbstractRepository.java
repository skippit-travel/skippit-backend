package com.skippit.repository;

import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

import java.util.List;

@NoRepositoryBean
public interface AbstractRepository<T extends BaseModel> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    List<T> findAllByStatus(Status status);

    @Modifying
    @Query("UPDATE #{#entityName} set status = com.skippit.model.base.Status.DELETED WHERE id = :id")
    void markDeleted(@Param("id") Long id);
}
