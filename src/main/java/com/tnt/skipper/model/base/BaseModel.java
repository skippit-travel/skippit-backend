package com.tnt.skipper.model.base;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Base class for every model.
 * Every database entity should extend this Class
 *
 * @author Thanos Tourikas
 *
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BaseModel implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Type(type = "java.lang.Long")
    @Column(name = "id", insertable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "SEQ_STORE")
    protected Long id;

    @JsonIgnore
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    protected Status status;

    @JsonIgnore
    @CreatedDate
    @Column(name = "inserted_at", updatable = false)
    protected LocalDateTime insertedAt;

    @JsonIgnore
    @LastModifiedDate
    @Column(name = "updated_at")
    protected LocalDateTime updatedAt;
}