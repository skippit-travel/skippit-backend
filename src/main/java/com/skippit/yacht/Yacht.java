package com.skippit.yacht;

import com.skippit.common.Status;
import com.skippit.common.Translation;
import com.skippit.product.Product;
import com.skippit.product.ProductType;
import com.skippit.provider.ProviderConnection;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(name = "skp_yacht")
@DiscriminatorValue(ProductType.YACHT_DISCRIMINATOR)
public class Yacht extends Product {
    @ManyToOne
    @JoinColumn(name = "vessel_fk", updatable = false)
    private Vessel vessel;

    @Column(name = "is_current")
    private Boolean current;

    @Enumerated(EnumType.STRING)
    private ListingManager manager;

    @ManyToOne
    @JoinColumn(name = "operator_fk")
    private Operator operator;

    @Enumerated(EnumType.STRING)
    private CharterType charterType;

    private Integer maxPersons;

    private String mainImage;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Translation description;

    @Builder.Default
    private Integer revision = 1;

    @Builder.Default
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private List<YachtImage> images = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "specs_connection_fk")
    private ProviderConnection specsConnection;

    @ManyToOne
    @JoinColumn(name = "presentation_connection_fk")
    private ProviderConnection presentationConnection;

    @ManyToOne
    @JoinColumn(name = "booking_connection_fk")
    private ProviderConnection bookingConnection;

    private Integer bookingSourceVersion;

    private Integer termsVersion;

    @Enumerated(EnumType.STRING)
    private ListingPause paused;

    @Enumerated(EnumType.STRING)
    private ListingReview review;

    @Builder.Default
    @ToString.Exclude
    @OneToMany(mappedBy = "yacht")
    @OrderBy("validFrom ASC NULLS FIRST")
    private List<YachtSchedule> schedules = new ArrayList<>();

    public String getName() {
        return vessel.getName();
    }

    public boolean isSellable() {
        return getStatus() == Status.ACTIVE && Boolean.TRUE.equals(current) && paused == null && review == null
                && (bookingConnection == null || bookingConnection.usableForBooking());
    }

    public boolean isSuppliedBy(ProviderConnection connection) {
        return Stream.of(specsConnection, presentationConnection, bookingConnection)
                .anyMatch(source -> source != null && Objects.equals(source.getId(), connection.getId()));
    }
}
