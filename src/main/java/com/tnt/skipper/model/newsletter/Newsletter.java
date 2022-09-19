package com.tnt.skipper.model.newsletter;

import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.base.BaseModel;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.*;

import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;
import javax.persistence.*;
import java.util.List;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
	name = "skp_newsletter",
	indexes = { @Index(columnList = "id", name = "skp_newsletter_id_idx") },
	uniqueConstraints = { @UniqueConstraint(columnNames = "email", name = "skp_newsletter_unique_email") }
)
@GenericGenerator(
	name = "SEQ_STORE",
	strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
	parameters = {
		@Parameter(name = "sequence_name", value = "newsletter_id_seq"),
		@Parameter(name = "initial_value", value = "1"),
		@Parameter(name = "increment_size", value = "1")
	}
)
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
public class Newsletter extends BaseModel {

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private NewsletterType type;

	@Column(name = "email")
	private String email;

	@Type(type = "jsonb")
	@Column(name = "account_types", columnDefinition = "jsonb")
	@Basic(fetch = FetchType.LAZY)
	private List<AccountType> accountTypes;

	@Column(name = "unsubscribe_token")
	private String unsubscribeToken;
}
