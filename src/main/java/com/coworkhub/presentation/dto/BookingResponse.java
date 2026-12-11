package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(Long id, Long roomId, Long memberId, LocalDateTime startTime, LocalDateTime endTime,
        int attendees, BookingStatus status, BigDecimal roomCost, BigDecimal servicesCost, BigDecimal totalCost,
        BigDecimal cancellationFee) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(b.getId(), b.getRoom().getId(), b.getMember().getId(), b.getStartTime(),
                b.getEndTime(), b.getAttendees(), b.getStatus(), b.getRoomCost(), b.getServicesCost(),
                b.getTotalCost(), b.getCancellationFee());
    }
}
