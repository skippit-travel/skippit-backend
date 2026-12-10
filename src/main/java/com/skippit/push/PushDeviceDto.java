package com.skippit.push;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PushDeviceDto(@NotNull @Pattern(regexp = "Expo(nent)?PushToken\\[[^\\]]{1,200}]") String token) {
}
