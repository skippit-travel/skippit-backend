package com.skippit.availability;

import com.querydsl.core.types.dsl.NumberExpression;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(
    name = "skp_availability_date",
    indexes = {
        @Index(columnList = "id", name = "availability_date_idx"),
        @Index(columnList = "availability_fk", name = "availability_date_availability_fk_idx"),
    }
)
public class AvailabilityDate {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "amount")
    private Integer amount;

    @Column(name = "discount")
    private Integer discount;

    @ManyToOne
    @JoinColumn(name = "availability_fk")
    private Availability availability;

    public int finalAmount() {
        if (discount == null) return amount;
        return amount - amount * discount / 100;
    }

    public static NumberExpression<Integer> finalAmount(QAvailabilityDate date) {
        return date.amount.subtract(date.amount.multiply(date.discount.coalesce(0)).divide(100));
    }
}
