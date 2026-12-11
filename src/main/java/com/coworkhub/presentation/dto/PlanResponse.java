package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

public record PlanResponse(Long id, String name, int includedHoursPerMonth, BigDecimal overageDiscount, int maxActiveBookings) {
}
