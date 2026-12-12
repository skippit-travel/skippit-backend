package com.skippit.yacht;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record ResumeYachtDto(
        @NotNull Integer bookingSourceVersion,
        @NotNull OldChannel oldChannel,
        @NotNull @AssertTrue Boolean commitmentsReconciled
) {}
