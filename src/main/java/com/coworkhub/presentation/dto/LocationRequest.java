package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;
import java.time.LocalTime;

public record LocationRequest(@NotBlank String name, @NotBlank String city, String address, @NotNull LocalTime openingTime, @NotNull LocalTime closingTime) {
}
