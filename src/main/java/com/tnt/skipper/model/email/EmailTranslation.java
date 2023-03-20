package com.tnt.skipper.model.email;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Locale;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_email_translation",
    indexes = {
        @Index(columnList = "id", name = "email_translation_id_idx"),
        @Index(columnList = "email_template_fk", name = "email_translation_email_template_fk_idx")
    })
public class EmailTranslation extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column
	private Locale locale;

	@Column
	private String subject;

	@Column(columnDefinition = "TEXT")
	private String body;
}
