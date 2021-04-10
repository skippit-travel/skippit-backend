package com.tnt.skipper.model.email;

import com.tnt.skipper.model.base.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;
import java.util.Locale;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_email_translation",
		indexes = {
				@Index(columnList = "id", name = "email_translation_id_idx"),
				@Index(columnList = "email_template_fk", name = "email_translation_email_template_fk_idx")
		})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "email_translation_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class EmailTranslation extends BaseModel {

	@Column
	private Locale locale;

	@Column
	private String subject;

	@Column
	private String body;

	/**
	 * Constructor
	 *
	 * @param id Translation id
	 * @param locale Locale of translation
	 * @param subject Subject of translation
	 * @param body Body of translation
	 */
	public EmailTranslation(Long id, Locale locale, String subject, String body) {
		this.id = id;
		this.locale = locale;
		this.subject = subject;
		this.body = body;
	}
}
