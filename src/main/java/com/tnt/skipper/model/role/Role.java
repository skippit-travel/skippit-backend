package com.tnt.skipper.model.role;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author Thanos Tourikas
 *
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_role", indexes = {
    @Index(columnList = "id", name = "role_id_idx")
})
public class Role extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    public static final String USER = "role.user";
    public static final String ADMIN = "role.admin";
    public static final String BUSINESS = "role.business";

    @Column
    private String code;

    @Column
    private String description;

    @ElementCollection(targetClass = PermissionEnum.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "skp_role_permission_assoc", joinColumns = @JoinColumn(name = "role_fk"))
    @Column(name = "permission", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<PermissionEnum> permissions = new HashSet<>();
}
