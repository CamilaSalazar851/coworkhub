package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PlanRequest(@NotBlank String name, @PositiveOrZero int includedHoursPerMonth, @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal overageDiscount, @Positive int maxActiveBookings) {
}
