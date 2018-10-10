package com.tnt.skipper.model.role;

import com.tnt.skipper.model.BaseModel;

import javax.persistence.*;
import java.security.Permission;
import java.util.List;

/**
 *
 * @author Thanos Tourikas
 *
 */
@Entity
@Table(name = "skpr_role",
        indexes = {
                @Index(columnList = "id", name = "skpr_role_id_idx")
        })
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_role_id_seq", allocationSize = 1)
public class Role extends BaseModel {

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
