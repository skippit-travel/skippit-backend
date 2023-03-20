package com.tnt.skipper.model.newsletter;

import com.tnt.skipper.model.account.AccountType;
import com.tnt.skipper.model.base.BaseModel;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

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
public class Newsletter extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private NewsletterType type;

	@Column(name = "email")
	private String email;

    @Type(JsonType.class)
	@Column(name = "account_types", columnDefinition = "jsonb")
	@Basic(fetch = FetchType.LAZY)
	private List<AccountType> accountTypes;

	@Column(name = "unsubscribe_token")
	private String unsubscribeToken;
}
