package com.tnt.skipper.model.role;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skpr_user_role_assoc", indexes = {
        @Index(columnList = "id", name = "skpr_user_role_assoc_id_idx"),
        @Index(columnList = "user_fk", name = "skpr_user_role_assoc_user_fk_idx"),
        @Index(columnList = "role_fk", name = "skpr_user_role_assoc_role_fk_idx")
})
@GenericGenerator(
        name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "skpr_user_role_assoc_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class UserRoleAssoc extends BaseModel {

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;

    @ManyToOne
    @JoinColumn(name = "role_fk")
    private Role role;
}
