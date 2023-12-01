package com.tnt.skipper.model.product.crew.assoc;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.CrewType;
import lombok.*;

import jakarta.persistence.*;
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
@Table(name = "skp_crew_type_assoc", indexes = {
		@Index(columnList = "crew_fk", name = "crew_type_assoc_idx")
})
public class CrewTypeAssoc {

	@EmbeddedId
	private ID id;

	@NonNull
	@ManyToOne
	@MapsId("crewFk")
	@JoinColumn(name = "crew_fk")
	private Crew crew;

	@NonNull
	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private CrewType type;

	@Data
	@Embeddable
	public static class ID implements Serializable {
		@Column(name = "crew_fk")
		private Long crewFk;
	}
}
