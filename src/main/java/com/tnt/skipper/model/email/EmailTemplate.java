package com.tnt.skipper.model.email;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_email_template",
    indexes = { @Index(columnList = "id", name = "email_template_id_idx") })
public class EmailTemplate extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column
	@Enumerated(EnumType.STRING)
	private EmailEvent event;

	@Embedded
	private EmailTemplateTest test = new EmailTemplateTest();

	@OneToMany(targetEntity = EmailTranslation.class, cascade = CascadeType.ALL)
	@JoinColumn(name = "email_template_fk", referencedColumnName = "id")
	private Set<EmailTranslation> translations = new HashSet<>();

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
