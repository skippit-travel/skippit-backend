package com.tnt.skipper.model.language;

import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Entity
@Table(name = "skpr_language", indexes = {
		@Index(columnList = "id", name = "skpr_language_id_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "skpr_language_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class Language extends BaseModel {
    private String iso;

	/**
	 * Constructor
	 *
	 * @param id The language id
	 * @param code The language code
	 * @param descr The language description
	 * @param iso The language iso
	 */
	public Language(Long id, String code, String descr, String iso) {
		this.id = id;
		this.code = code;
		this.descr = descr;
		this.iso = iso;
	}
}
