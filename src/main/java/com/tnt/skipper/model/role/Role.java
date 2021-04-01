package com.tnt.skipper.model.role;

import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 *
 * @author Thanos Tourikas
 *
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_role", indexes = {
        @Index(columnList = "id", name = "role_id_idx")
})
@GenericGenerator(
        name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "role_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class Role extends BaseModel {

        public static final String ADMIN = "role.admin";
        public static final String USER = "role.user";
        public static final String BUSINESS_ACCOUNT = "role.business";

        @Column
        private String code;

        @Column
        private String description;

        @OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "role")
        private List<RolePermissionAssoc> permissionAssocs;

        @ElementCollection(targetClass = PermissionEnum.class)
        @CollectionTable(name = "skp_role_permission_assoc", joinColumns = @JoinColumn(name = "role_fk"))
        @Column(name = "permission", nullable = false)
        @Enumerated(EnumType.STRING)
        private Set<PermissionEnum> permissions = new HashSet<>();

        /**
         * Constructor
         *
         * @param id The role id
         * @param code The role code
         * @param description The role description
         */
        public Role(Long id, String code, String description, Set<PermissionEnum> permissions) {
                this.id = id;
                this.code = code;
                this.description = description;
                this.permissions = permissions;
        }
}
