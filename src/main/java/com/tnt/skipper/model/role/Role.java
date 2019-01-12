package com.tnt.skipper.model.role;

import com.tnt.skipper.model.base.BaseModel;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author Thanos Tourikas
 *
 */
@Entity
@Table(name = "skpr_role", indexes = {
        @Index(columnList = "id", name = "skpr_role_id_idx")
})
@GenericGenerator(
        name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "skpr_role_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class Role extends BaseModel {

        public static final String ADMIN = "role.admin";
        public static final String BUSINESS_ACCOUNT = "role.business.account";

//    @ManyToMany(fetch = FetchType.EAGER)
//    @JoinTable(name = "permission_role", joinColumns = {
//            @JoinColumn(name = "role_id", referencedColumnName = "id") }, inverseJoinColumns = {
//            @JoinColumn(name = "permission_id", referencedColumnName = "id") })
//    private List<Permission> permissions;
//
//    public List<Permission> getPermissions() {
//        return permissions;
//    }
//
//    public void setPermissions(List<Permission> permissions) {
//        this.permissions = permissions;
//    }
}
