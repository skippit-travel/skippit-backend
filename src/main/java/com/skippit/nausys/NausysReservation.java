package com.skippit.nausys;

import com.skippit.common.BaseModel;
import com.skippit.nausys.dto.NAUSYS_RestYachtReservation;
import com.skippit.provider.SupplierState;
import com.skippit.provider.SupplierStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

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

    public static NausysReservation of(Long bookingId, NAUSYS_RestYachtReservation reservation) {
        return NausysReservation.builder()
                .bookingId(bookingId)
                .nausysId(reservation.getId())
                .uuid(reservation.getUuid())
                .reservationStatus(reservation.getReservationStatus())
                .optionTill(reservation.getOptionTill())
                .approved(reservation.getApproved())
                .build();
    }
}
