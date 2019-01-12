package com.tnt.skipper.model.language;

import com.tnt.skipper.model.base.BaseModel;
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

	public String getIso() {
		return iso;
	}

	public void setIso(String iso) {
		this.iso = iso;
	}
}
