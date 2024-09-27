package com.skippit.model.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "ycht_category_mapping", indexes = {
    @Index(columnList = "category_fk,external_category_id,source", name = "ycht_category_mapping_idx")
})
public class YachtCategoryMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("categoryFk")
    @JoinColumn(name = "category_fk")
    private YachtCategory category;

    @NotNull
    @Column(name = "external_category_id")
    private Long externalCategoryId;

    @NotNull
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "category_fk")
        private Long categoryFk;

        @Column(name = "external_category_id", insertable = false, updatable = false)
        private Long externalCategoryId;

        @Enumerated(EnumType.STRING)
        @Column(name = "source", insertable = false, updatable = false)
        private BookingManagerSource source;
    }
}
