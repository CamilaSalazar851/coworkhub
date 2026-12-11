package com.coworkhub.presentation.dto;


public record Consumption(String month, double includedHours, double usedHours, double remainingHours, double extraHours) {
}
