package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.qualification.Qualification;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@Entity
@Table(name = "skp_profile_qualification_assoc", indexes = {
		@Index(columnList = "id", name = "profile_qualification_assoc_id_idx"),
		@Index(columnList = "qualification_fk", name = "profile_qualification_assoc_qualification_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@org.hibernate.annotations.Parameter(name = "sequence_name", value = "profile_qualification_assoc_id_seq"),
				@org.hibernate.annotations.Parameter(name = "initial_value", value = "1"),
				@org.hibernate.annotations.Parameter(name = "increment_size", value = "1")
		}
)
public class ProfileQualificationAssoc implements Serializable {

	@Id
	@Type(type = "java.lang.Long")
	@Column(name = "id", insertable = false, updatable = false)
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "SEQ_STORE")
	protected Long id;

	@ManyToOne
	@JoinColumn(name = "qualification_fk")
	private Qualification qualification;

	@Column(name = "other")
	private String other;
}
