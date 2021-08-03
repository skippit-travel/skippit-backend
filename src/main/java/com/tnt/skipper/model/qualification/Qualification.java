package com.tnt.skipper.model.qualification;

import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_qualification", indexes = {
		@Index(columnList = "id", name = "qualification_id_idx"),
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "qualification_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Qualification extends BaseModel {

	@Column
	private String title;

	@Column
	private String country;

	@Column
	@Enumerated(EnumType.STRING)
	private QualificationType type;
}
