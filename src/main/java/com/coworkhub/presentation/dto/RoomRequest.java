package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;
import com.coworkhub.persistence.entity.*;
import java.math.BigDecimal;
import java.util.Set;

public record RoomRequest(@NotBlank String name, @NotNull RoomType type, @Positive int capacity, @NotNull @PositiveOrZero BigDecimal hourlyRate, Boolean active, @NotNull Long locationId, Set<Long> equipmentIds) {
}
