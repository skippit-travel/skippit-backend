package com.tnt.skipper.model.product.crew.assoc;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.general.Tag;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "skp_crew_tag_assoc", indexes = {
		@Index(columnList = "crew_fk,tag_fk", name = "crew_tag_assoc_id_idx"),
		@Index(columnList = "crew_fk", name = "crew_tag_assoc_crew_fk_idx"),
		@Index(columnList = "tag_fk", name = "crew_tag_assoc_tag_fk_idx")
})
public class CrewTagAssoc {

	@EmbeddedId
	private CrewTagAssoc.ID id;

	@NonNull
	@ManyToOne
	@MapsId("crewFk")
	@JoinColumn(name = "crew_fk")
	private Crew crew;

	@NonNull
	@ManyToOne
	@MapsId("tagFk")
	@JoinColumn(name = "tag_fk")
	private Tag tag;

	@Data
	@Embeddable
	public static class ID implements Serializable {

		@Column(name = "crew_fk")
		private Long crewFk;

		@Column(name = "tag_fk")
		private Long tagFk;
	}
}
