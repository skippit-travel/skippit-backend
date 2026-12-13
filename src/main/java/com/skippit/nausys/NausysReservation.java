package com.skippit.nausys;

import com.skippit.common.BaseModel;
import com.skippit.provider.SupplierState;
import com.skippit.provider.SupplierStatus;
import jakarta.persistence.Column;
import tools.jackson.databind.JsonNode;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_nausys_reservation")
public class NausysReservation extends BaseModel {
    public static final String OPTION = "OPTION";
    public static final String RESERVATION = "RESERVATION";

    // no foreign key: the row is saved in its own transaction while the booking is locked, and a check of that key would wait for the lock
    @Id
    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "nausys_id")
    private Long nausysId;

    @Column(name = "uuid")
    private String uuid;

    @Column(name = "reservation_status")
    private String reservationStatus;

    @Column(name = "option_till")
    private String optionTill;

    @Column(name = "approved")
    private Boolean approved;

    @Column(name = "yacht_id")
    private Long yachtId;

    @Column(name = "period_from")
    private String periodFrom;

    @Column(name = "period_to")
    private String periodTo;

    @Column(name = "location_from_id")
    private Long locationFromId;

    @Column(name = "location_to_id")
    private Long locationToId;

    @Column(name = "client_price")
    private BigDecimal clientPrice;

    @Column(name = "reservation_currency")
    private String currency;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    @Override
    public Long getId() {
        return bookingId;
    }

    public boolean isOption() {
        return OPTION.equals(reservationStatus);
    }

    public boolean awaitsApproval() {
        return isOption() && Boolean.FALSE.equals(approved);
    }

    public boolean isReservation() {
        return RESERVATION.equals(reservationStatus);
    }

    public SupplierState state() {
        SupplierStatus status = switch (Objects.requireNonNullElse(reservationStatus, "")) {
            case OPTION -> awaitsApproval() ? SupplierStatus.NEEDS_APPROVAL : SupplierStatus.HELD;
            case RESERVATION -> SupplierStatus.CONFIRMED;
            case "STORNO" -> SupplierStatus.RELEASED;
            default -> SupplierStatus.UNCONFIRMED;
        };
        return new SupplierState(status, nausysId == null ? null : nausysId.toString(), isOption() ? optionTill : null);
    }

    public static NausysReservation of(Long bookingId, JsonNode reservation) {
        return NausysReservation.builder()
                .bookingId(bookingId)
                .nausysId(reservation.path("id").asLong())
                .uuid(text(reservation, "uuid"))
                .reservationStatus(text(reservation, "reservationStatus"))
                .optionTill(text(reservation, "optionTill"))
                .approved(reservation.path("approved").isBoolean() ? reservation.path("approved").asBoolean() : null)
                .yachtId(reservation.path("yachtId").isIntegralNumber() ? reservation.path("yachtId").asLong() : null)
                .periodFrom(text(reservation, "periodFrom"))
                .periodTo(text(reservation, "periodTo"))
                .locationFromId(reservation.path("locationFromId").isIntegralNumber() ? reservation.path("locationFromId").asLong() : null)
                .locationToId(reservation.path("locationToId").isIntegralNumber() ? reservation.path("locationToId").asLong() : null)
                .clientPrice(reservation.path("clientPrice").isMissingNode() || reservation.path("clientPrice").isNull() ? null
                        : new BigDecimal(reservation.path("clientPrice").asString()))
                .currency(text(reservation, "currency"))
                .checkedAt(LocalDateTime.now())
                .build();
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asString();
    }
}
