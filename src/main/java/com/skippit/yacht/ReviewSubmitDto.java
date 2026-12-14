package com.skippit.yacht;

import jakarta.validation.constraints.Size;

public record ReviewSubmitDto(@Size(max = 2000) String note) {
}
