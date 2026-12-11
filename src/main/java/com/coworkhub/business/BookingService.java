package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.presentation.dto.*;
import java.time.*;
import java.util.List;

public interface BookingService {
    BookingResponse create(BookingRequest request);
    BookingResponse addService(Long id, BookingRequest.Item item);
    void removeService(Long id, Long serviceId);
    BookingResponse find(Long id);
    List<BookingResponse> search(Long memberId, Long roomId, LocalDate date, BookingStatus status);
    BookingResponse confirm(Long id);
    BookingResponse cancel(Long id);
    BookingResponse complete(Long id);
    List<RoomResponse> available(Long locationId, LocalDate date, LocalTime start, LocalTime end, int minCapacity, List<Long> equipmentIds);
}
