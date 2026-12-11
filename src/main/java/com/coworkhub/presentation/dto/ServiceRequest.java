package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ServiceRequest(@NotBlank String name, @NotNull @PositiveOrZero BigDecimal unitPrice) {
}
