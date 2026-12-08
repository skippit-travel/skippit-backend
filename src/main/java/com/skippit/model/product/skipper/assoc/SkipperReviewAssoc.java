package com.skippit.model.product.skipper.assoc;

import com.skippit.model.product.skipper.Skipper;
import com.skippit.model.review.Review;
import lombok.*;

import jakarta.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_crew_review_assoc", indexes = {
    @Index(columnList = "crew_fk,review_fk", name = "crew_review_assoc_id_idx"),
    @Index(columnList = "crew_fk", name = "crew_review_assoc_crew_fk_idx"),
    @Index(columnList = "review_fk", name = "crew_review_assoc_review_fk_idx")
})
public class SkipperReviewAssoc {
    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("skipperFk")
    @JoinColumn(name = "crew_fk")
    private Skipper skipper;

    @NonNull
    @ManyToOne
    @MapsId("reviewFk")
    @JoinColumn(name = "review_fk")
    private Review review;

    @Data
    @Embeddable
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ID implements Serializable {
        @Column(name = "crew_fk")
        private Long skipperFk;

        @Column(name = "review_fk")
        private Long reviewFk;
    }
}
