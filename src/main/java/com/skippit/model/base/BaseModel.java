package com.skippit.model.base;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Base class for every model.
 * Every database entity should extend this Class
 *
 * @author Thanos Tourikas
 *
 */
@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseModel implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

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

//    @CreatedBy
//    @ManyToOne(cascade = {CascadeType.DETACH})
//    @JoinColumn(name = "inserted_by")
//    protected User insertedBy;
//
//    @LastModifiedBy
//    @ManyToOne(cascade = {CascadeType.DETACH})
//    @JoinColumn(name = "updated_by")
//    protected User updatedBy;

    public abstract Long getId();

    /**
     * Determines if the status of the model matches any of the given Status values.
     *
     * @param statuses The Status values to check for a match
     * @return boolean
     */
    public boolean anyStatus(Status ...statuses) {
        if (statuses == null) return false;
        return Arrays.asList(statuses).contains(this.status);
    }
}