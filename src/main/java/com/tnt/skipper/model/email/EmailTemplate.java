package com.tnt.skipper.model.email;

import com.tnt.skipper.model.base.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_email_template",
		indexes = { @Index(columnList = "id", name = "email_template_id_idx") })
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@org.hibernate.annotations.Parameter(name = "sequence_name", value = "email_template_id_seq"),
				@org.hibernate.annotations.Parameter(name = "initial_value", value = "1"),
				@org.hibernate.annotations.Parameter(name = "increment_size", value = "1")
		}
)
public class EmailTemplate extends BaseModel {

	@Column
	@Enumerated(EnumType.STRING)
	private EmailEvent event;

	@Embedded
	private EmailTemplateTest test = new EmailTemplateTest();

	@OneToMany(targetEntity = EmailTranslation.class, cascade = CascadeType.ALL)
	@JoinColumn(name = "email_template_fk", referencedColumnName = "id")
	private Set<EmailTranslation> translations = new HashSet<>();

	/**
	 * Constructor
	 *
	 * @param id Template id
	 * @param event Email event
	 * @param translations Email translation
	 */
	public EmailTemplate(Long id, EmailEvent event, Set<EmailTranslation> translations) {
		this.id = id;
		this.event = event;
		this.translations = translations;
	}

	/**
	 * Get Subject by locale or English if null
	 *
	 * @param locale The subject locale
	 * @return Subject translated in {@param locale}
	 */
	public String getSubject(Locale locale) {
		Locale localeLocal = locale != null ? locale : Locale.ENGLISH;
		return translations
				.stream()
				.filter(translation -> translation.getLocale().equals(localeLocal))
				.findFirst()
				.map(EmailTranslation::getSubject)
				.orElse(null);
	}

	/**
	 * Get Body by locale or English if null
	 *
	 * @param locale The body locale
	 * @return Body translated in {@param locale}
	 */
	public String getBody(Locale locale) {
		Locale localeLocal = locale != null ? locale : Locale.ENGLISH;
		return translations
				.stream()
				.filter(translation -> translation.getLocale().equals(localeLocal))
				.findFirst()
				.map(EmailTranslation::getBody)
				.orElse(null);
	}
}
