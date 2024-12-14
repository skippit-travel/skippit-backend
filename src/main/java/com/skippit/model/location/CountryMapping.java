package com.skippit.model.location;

import com.skippit.model.product.BookingManagerSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "skp_country_mapping", indexes = {
    @Index(columnList = "country_fk,external_country_id,source", name = "skp_country_mapping_idx")
})
public class CountryMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("countryFk")
    @JoinColumn(name = "country_fk")
    private Country country;

    @NotNull
    @Column(name = "external_country_id", insertable = false, updatable = false)
    private Long externalCountryId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", insertable = false, updatable = false)
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "country_fk")
        private Long countryFk;

        @Column(name = "external_country_id")
        private Long externalCountryId;

        @Enumerated(EnumType.STRING)
        private BookingManagerSource source;
    }
}
