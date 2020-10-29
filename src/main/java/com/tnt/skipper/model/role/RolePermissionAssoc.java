package com.tnt.skipper.model.role;

import com.tnt.skipper.model.base.BaseModel;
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
@Table(name = "skpr_role_permission_assoc", indexes = {
		@Index(columnList = "id", name = "skpr_role_permission_assoc_id_idx"),
		@Index(columnList = "role_fk", name = "skpr_role_permission_assoc_role_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_role_permission_assoc_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class RolePermissionAssoc extends BaseModel {

	@ManyToOne
	@JoinColumn(name = "role_fk")
	private Role role;

	@Enumerated(EnumType.STRING)
	@Column(name = "permission")
	private PermissionEnum permission;
}
