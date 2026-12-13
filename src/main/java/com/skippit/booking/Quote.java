package com.skippit.booking;

import com.skippit.location.Place;
import com.skippit.provider.OperatorBase;
import com.skippit.provider.PriceBreakdown;
import com.skippit.provider.ProviderConnection;
import com.skippit.skipper.Skipper;
import com.skippit.yacht.Yacht;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "skp_quote")
public class Quote {
    public static final String CURRENCY = "EUR";

    @Id
    private UUID id;

    private LocalDateTime insertedAt;

    private LocalDateTime expiresAt;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_fk")
    private Yacht product;

    @Column(name = "date_from")
    private LocalDate from;

    @Column(name = "date_to")
    private LocalDate to;

    private Integer guests;

    @ManyToOne
    @JoinColumn(name = "departure_fk")
    private Place departure;

    @ManyToOne
    @JoinColumn(name = "return_fk")
    private Place returnPoint;

    @ManyToOne
    @JoinColumn(name = "booking_connection_fk")
    private ProviderConnection bookingConnection;

    private Integer bookingSourceVersion;

    private Integer termsVersion;

    @Embedded
    private Offer offer;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skipper_fk")
    private Skipper skipper;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "skipper_amount")),
            @AttributeOverride(name = "commission", column = @Column(name = "skipper_commission")),
            @AttributeOverride(name = "vat", column = @Column(name = "skipper_vat")),
            @AttributeOverride(name = "total", column = @Column(name = "skipper_total"))
    })
    private Offer skipperOffer;

    private String currency;

    private Boolean highSeason;

    @Embedded
    private Cancellation cancellation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_fk")
    private OperatorBase base;

    private LocalTime checkInTime;

    private LocalTime checkOutTime;

    private boolean live;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private PriceBreakdown breakdown;

    @ToString.Exclude
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String supplierTerms;

    public boolean isExpired(LocalDateTime now) {
        return !expiresAt.isAfter(now);
    }

    public boolean isFor(Long productId, LocalDate from, LocalDate to, Integer guests) {
        return product.getId().equals(productId) && this.from.equals(from) && this.to.equals(to) && this.guests.equals(guests);
    }

    public boolean sameTerms(Quote other) {
        return Objects.equals(departure.getId(), other.departure.getId())
                && Objects.equals(returnPoint.getId(), other.returnPoint.getId())
                && Objects.equals(connectionId(), other.connectionId())
                && bookingSourceVersion.equals(other.bookingSourceVersion)
                && termsVersion.equals(other.termsVersion)
                && offer.equals(other.offer)
                && Objects.equals(skipperId(), other.skipperId())
                && Objects.equals(skipperOffer, other.skipperOffer)
                && currency.equals(other.currency)
                && highSeason.equals(other.highSeason)
                && cancellation.equals(other.cancellation)
                && Objects.equals(checkInTime, other.checkInTime)
                && Objects.equals(checkOutTime, other.checkOutTime)
                && Objects.equals(breakdown, other.breakdown);
    }

    private Long skipperId() {
        return skipper == null ? null : skipper.getId();
    }

    private Long connectionId() {
        return bookingConnection == null ? null : bookingConnection.getId();
    }
}
