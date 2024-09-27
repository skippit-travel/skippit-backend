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
@Table(name = "ycht_model_mapping", indexes = {
    @Index(columnList = "yacht_model_fk,external_model_id,source", name = "ycht_model_mapping_idx")
})
public class YachtModelMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("modelFk")
    @JoinColumn(name = "model_fk")
    private YachtModel model;

    @NotNull
    @Column(name = "external_model_id")
    private Long externalModelId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "model_fk")
        private Long modelFk;

        @Column(name = "external_model_id", insertable = false, updatable = false)
        private Long externalModelId;

        @Enumerated(EnumType.STRING)
        @Column(name = "source", insertable = false, updatable = false)
        private BookingManagerSource source;
    }
}
