package com.coworkhub.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public record BookingRequest(@NotNull Long roomId, @NotNull Long memberId, @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime, @Positive int attendees, List<@Valid Item> services) {
    public record Item(@NotNull Long serviceId, @Positive int quantity) {
    }
}
