package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;

public record EquipmentRequest(@NotBlank String name) {
}
