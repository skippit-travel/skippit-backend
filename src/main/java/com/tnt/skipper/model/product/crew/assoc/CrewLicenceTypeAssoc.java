package com.tnt.skipper.model.product.crew.assoc;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.qualification.LicenceType;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@ToString(exclude = {"crew", "type"})
@Entity
@Table(name = "skp_crew_licence_type_assoc", indexes = {
		@Index(columnList = "crew_fk", name = "crew_licence_type_assoc_crew_fk_idx")
})
public class CrewLicenceTypeAssoc {

	@EmbeddedId
	private ID id;

	@NonNull
	@ManyToOne
	@MapsId("crewFk")
	@JoinColumn(name = "crew_fk")
	private Crew crew;

	@NonNull
	@Enumerated(EnumType.STRING)
	@Column(name = "type", insertable = false, updatable = false)
	private LicenceType type;

	@Data
	@Embeddable
	public static class ID implements Serializable {
		@Column(name = "crew_fk")
		private Long crewFk;

        @Column(name = "type", insertable = false, updatable = false)
        private String type;
	}
}
