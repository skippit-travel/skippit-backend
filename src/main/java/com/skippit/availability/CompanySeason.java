package com.skippit.availability;

import java.time.LocalDate;

public record CompanySeason(String companyId, LocalDate lastDate) {
}
