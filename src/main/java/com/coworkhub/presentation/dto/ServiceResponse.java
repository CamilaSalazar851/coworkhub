package com.coworkhub.presentation.dto;

import java.math.BigDecimal;

public record ServiceResponse(Long id, String name, BigDecimal unitPrice) {
}
