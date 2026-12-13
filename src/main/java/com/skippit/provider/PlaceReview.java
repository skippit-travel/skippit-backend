package com.skippit.provider;

import com.skippit.common.BaseModel;
import com.skippit.location.Country;
import com.skippit.location.Place;
import com.skippit.user.User;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_place_review")
public class PlaceReview extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_place_review_generator")
    @SequenceGenerator(name = "skp_place_review_generator", sequenceName = "skp_place_review_seq")
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    @Enumerated(EnumType.STRING)
    private ExternalRefKind kind;

    private String externalKey;

    private String supplierName;

    private String fingerprint;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_fk")
    private Country country;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_fk")
    private Place region;

    @Enumerated(EnumType.STRING)
    private PlaceReviewReason reason;

    private String detail;

    @Builder.Default
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<Long> candidates = new ArrayList<>();

    @Builder.Default
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> affected = new ArrayList<>();

    private String resolution;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by_fk")
    private User resolvedBy;

    private LocalDateTime resolvedAt;
}
