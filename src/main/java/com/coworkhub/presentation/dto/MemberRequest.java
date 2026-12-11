package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.*;

public record MemberRequest(@NotBlank String documentNumber, @NotBlank String fullName, @NotBlank @Email String email,
        @NotNull Long planId, @NotBlank String username, @NotBlank @Size(min = 6) String password) {
}
