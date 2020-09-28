package com.tnt.skipper.model.tag;

import com.tnt.skipper.model.base.BaseModel;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;

/**
 *
 * @author TnT
 *
 */
@Entity
@NoArgsConstructor
@Table(name = "skpr_character", indexes = {
		@Index(columnList = "id", name = "skpr_character_id_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_character_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Character extends BaseModel {

	/**
	 * Constructor
	 *
	 * @param id The character id
	 * @param code The character code
	 * @param descr The character description
	 */
	public Character(Long id, String code, String descr) {
		this.id = id;
		this.code = code;
		this.descr = descr;
	}
}
