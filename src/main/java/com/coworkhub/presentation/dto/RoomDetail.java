package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.*;
import java.math.BigDecimal;
import java.util.List;

public record RoomDetail(Long id, String name, RoomType type, int capacity, BigDecimal hourlyRate, boolean active, Long locationId, List<Long> equipmentIds) {
}
