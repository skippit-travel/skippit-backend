package com.skippit.model.newsletter;

import com.skippit.model.product.skipper.SkipperType;
import com.skippit.model.base.BaseModel;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.util.List;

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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_newsletter_generator")
    @SequenceGenerator(name = "skp_newsletter_generator", sequenceName = "skp_newsletter_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private NewsletterType type;

    @Column(name = "email")
    private String email;

    @Type(JsonType.class)
    @Column(name = "crew_types", columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private List<SkipperType> skipperTypes;

    @Column(name = "unsubscribe_token")
    private String unsubscribeToken;
}
