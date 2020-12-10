package com.tnt.skipper.model.role;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "skp_role_permission_assoc", indexes = {
		@Index(columnList = "role_fk", name = "role_permission_assoc_id_idx"),
		@Index(columnList = "role_fk", name = "role_permission_assoc_role_fk_idx")
})
public class RolePermissionAssoc {

	@EmbeddedId
	private ID id;

	@NonNull
	@ManyToOne
	@MapsId("roleFk")
	@JoinColumn(name = "role_fk")
	private Role role;

	@NonNull
	@Enumerated(EnumType.STRING)
	@Column(name = "permission")
	private PermissionEnum permission;

	@Data
	@Embeddable
	public static class ID implements Serializable {
		@Column(name = "role_fk")
		private Long roleFk;
	}
}
