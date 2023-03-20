package com.tnt.skipper.model.role;

import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_user_role_assoc", indexes = {
    @Index(columnList = "user_fk,role_fk", name = "user_role_assoc_id_idx"),
    @Index(columnList = "user_fk", name = "user_role_assoc_user_fk_idx"),
    @Index(columnList = "role_fk", name = "user_role_assoc_role_fk_idx")
})
public class UserRoleAssoc {

    @EmbeddedId
    private UserRoleAssoc.ID id;

    @NonNull
    @ManyToOne
    @MapsId("userFk")
    @JoinColumn(name = "user_fk")
    private User user;

    @NonNull
    @ManyToOne
    @MapsId("roleFk")
    @JoinColumn(name = "role_fk")
    private Role role;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "user_fk")
        private Long userFk;

        @Column(name = "role_fk")
        private Long roleFk;
    }
}
