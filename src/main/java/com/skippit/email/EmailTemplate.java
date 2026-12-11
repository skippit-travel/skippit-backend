package com.skippit.email;

import com.skippit.common.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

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

    public String getSubject(Locale locale) {
        return findTranslation(locale).map(EmailTranslation::getSubject).orElse(null);
    }

    public String getBody(Locale locale) {
        return findTranslation(locale).map(EmailTranslation::getBody).orElse(null);
    }

    private Optional<EmailTranslation> findTranslation(Locale locale) {
        return Stream.of(locale, Locale.ENGLISH)
                .flatMap(candidate -> translations.stream().filter(translation -> translation.getLocale().equals(candidate)))
                .findFirst();
    }
}
