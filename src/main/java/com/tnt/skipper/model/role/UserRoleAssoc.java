package com.tnt.skipper.model.role;

import com.tnt.skipper.model.BaseModel;
import com.tnt.skipper.model.user.User;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_user_role_assoc",
        indexes = {
                @Index(columnList = "id", name = "skpr_user_role_assoc_id_idx"),
                @Index(columnList = "user_fk", name = "skpr_user_role_assoc_user_fk_idx"),
                @Index(columnList = "role_fk", name = "skpr_user_role_assoc_role_fk_idx")
        })
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_user_role_assoc_id_seq", allocationSize = 1)
public class UserRoleAssoc extends BaseModel {

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;

    @ManyToOne
    @JoinColumn(name = "role_fk")
    private Role role;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
