package com.skippit.booking;

import com.skippit.availability.AvailabilityDate;
import com.skippit.common.ListUtils;
import com.skippit.settings.CommissionType;
import com.skippit.settings.SkippitSettings;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class Offer implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private Integer amount;
    private Integer commission;
    private Integer vat;
    private Integer total;

    public static Offer of(int amount, SkippitSettings settings) {
        int commission = commission(amount, settings);
        int vat = (amount + commission) * settings.getVat() / 100;
        return new Offer(amount, commission, vat, amount + commission + vat);
    }

    public static Offer forDates(List<LocalDate> days, List<AvailabilityDate> availabilities, SkippitSettings settings) {
        if (ListUtils.isEmpty(availabilities) || ListUtils.isEmpty(days)) return null;
        int amount = availabilities
                .stream()
                .filter(av -> days.contains(av.getDate()))
                .mapToInt(AvailabilityDate::finalAmount)
                .sum();
        return of(amount, settings);
    }

    private static int commission(int amount, SkippitSettings settings) {
        if (CommissionType.FIXED.equals(settings.getCommissionType())) {
            return settings.getCommission();
        }
        if (CommissionType.PERCENTAGE.equals(settings.getCommissionType())) {
            return amount * settings.getCommission() / 100;
        }
        return 0;
    }
}
