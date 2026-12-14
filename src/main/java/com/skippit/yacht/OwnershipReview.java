package com.skippit.yacht;

import com.skippit.common.BaseModel;
import com.skippit.provider.ProviderGrant;
import com.skippit.storage.SkippitFile;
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
@Table(name = "skp_ownership_review")
public class OwnershipReview extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_ownership_review_generator")
    @SequenceGenerator(name = "skp_ownership_review_generator", sequenceName = "skp_ownership_review_seq")
    private Long id;

    @Enumerated(EnumType.STRING)
    private ReviewKind kind;

    @Enumerated(EnumType.STRING)
    private ReviewState state;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_fk")
    private User owner;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "yacht_fk")
    private Yacht yacht;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grant_fk")
    private ProviderGrant grant;

    private String scope;

    private String externalKey;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private ReviewProposal proposal;

    private Integer revision;

    private String note;

    private String reason;

    private LocalDateTime submittedAt;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by_fk")
    private User decidedBy;

    private LocalDateTime decidedAt;

    @Builder.Default
    @ToString.Exclude
    @ManyToMany
    @JoinTable(name = "skp_ownership_review_file", joinColumns = @JoinColumn(name = "review_fk"), inverseJoinColumns = @JoinColumn(name = "file_fk"))
    @OrderBy("id ASC")
    private List<SkippitFile> proofs = new ArrayList<>();

    @Builder.Default
    @ToString.Exclude
    @OneToMany(mappedBy = "review", cascade = CascadeType.ALL)
    @OrderBy("at ASC, id ASC")
    private List<ReviewEvent> events = new ArrayList<>();

    public void record(ReviewAction action, User actor, LocalDateTime at, String reason) {
        events.add(ReviewEvent.builder().review(this).action(action).actor(actor).at(at).reason(reason).build());
    }
}
