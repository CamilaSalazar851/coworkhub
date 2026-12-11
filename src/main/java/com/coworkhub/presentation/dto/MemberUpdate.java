package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;

public record MemberUpdate(@NotBlank String fullName, @NotBlank @Email String email, @NotNull Long planId) {
}
