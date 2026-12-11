package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import java.math.*;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class BookingServiceImpl implements BookingService {

    private static final List<BookingStatus> ACTIVE = List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final MemberRepository members;
    private final AdditionalServiceRepository services;
    private final Clock clock;

    @Override
    public BookingResponse create(BookingRequest req) {
        LocalDateTime start = req.startTime();
        LocalDateTime end = req.endTime();
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < 30 || minutes > 480 || minutes % 30 != 0 || !start.toLocalDate().equals(end.toLocalDate())) {
            throw BusinessException.rule("RN-02", "La reserva debe durar entre 30 min y 8 h, en bloques de 30 min");
        }
        // Se bloquea la sala: si llegan dos solicitudes a la vez, la segunda espera
        Room room = rooms.lockById(req.roomId()).orElseThrow(() -> BusinessException.notFound("La sala"));
        Member member = members.findById(req.memberId()).orElseThrow(() -> BusinessException.notFound("El miembro"));
        Location location = room.getLocation();
        LocalDateTime now = LocalDateTime.now(clock);
        if (start.toLocalTime().isBefore(location.getOpeningTime()) || end.toLocalTime().isAfter(location.getClosingTime())
                || start.isBefore(now.plusHours(1))) {
            throw BusinessException.rule("RN-03", "Fuera del horario de la sede o con menos de 1 h de anticipacion");
        }
        if (!room.isActive() || req.attendees() > room.getCapacity()) {
            throw BusinessException.rule("RN-04", "Sala inactiva o capacidad superada");
        }
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw BusinessException.rule("RN-05", "El miembro esta suspendido");
        }
        if (bookings.countByMemberIdAndStatusInAndStartTimeAfter(member.getId(), ACTIVE, now)
                >= member.getPlan().getMaxActiveBookings()) {
            throw BusinessException.rule("RN-06", "Se alcanzo el maximo de reservas activas del plan");
        }
        if (bookings.busyRooms(start, end, ACTIVE).contains(room.getId())) {
            throw BusinessException.rule("RN-01", "La sala ya esta reservada en ese horario");
        }
        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setMember(member);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setAttendees(req.attendees());
        booking.setRoomCost(roomCost(member, room, start, minutes));
        Optional.ofNullable(req.services()).orElse(List.of()).forEach(line -> addItem(booking, line));
        recalculate(booking);
        return BookingResponse.from(bookings.save(booking));
    }

    @Override
    public BookingResponse addService(Long id, BookingRequest.Item line) {
        Booking booking = pending(id);
        addItem(booking, line);
        recalculate(booking);
        return BookingResponse.from(booking);
    }

    @Override
    public void removeService(Long id, Long serviceId) {
        Booking booking = pending(id);
        if (!booking.getItems().removeIf(i -> i.getService().getId().equals(serviceId))) {
            throw BusinessException.notFound("El servicio en la reserva");
        }
        recalculate(booking);
    }

    // RN-10: los servicios solo se cambian en reservas PENDING
    private Booking pending(Long id) {
        Booking booking = get(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw BusinessException.rule("RN-10", "Solo se cambian servicios de reservas PENDING");
        }
        return booking;
    }

    private void addItem(Booking booking, BookingRequest.Item line) {
        AdditionalService service = services.findById(line.serviceId())
                .orElseThrow(() -> BusinessException.notFound("El servicio"));
        BookingItem item = new BookingItem();
        item.setBooking(booking);
        item.setService(service);
        item.setQuantity(line.quantity());
        item.setAppliedUnitPrice(service.getUnitPrice());
        booking.getItems().add(item);
    }

    private void recalculate(Booking booking) {
        booking.setServicesCost(booking.getItems().stream()
                .map(i -> i.getAppliedUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        booking.setTotalCost(booking.getRoomCost().add(booking.getServicesCost()));
    }

    // RN-07: las horas incluidas en el plan son gratis; las demas llevan descuento
    private BigDecimal roomCost(Member member, Room room, LocalDateTime start, long minutes) {
        LocalDateTime month = start.toLocalDate().withDayOfMonth(1).atStartOfDay();
        long used = bookings.findByMemberIdAndStatusNotAndStartTimeBetween(member.getId(), BookingStatus.CANCELLED,
                        month, month.plusMonths(1).minusSeconds(1)).stream()
                .mapToLong(b -> Duration.between(b.getStartTime(), b.getEndTime()).toMinutes())
                .sum();
        long free = Math.max(0, member.getPlan().getIncludedHoursPerMonth() * 60L - used);
        long extra = Math.max(0, minutes - free);
        BigDecimal factor = BigDecimal.valueOf(100).subtract(member.getPlan().getOverageDiscount());
        return room.getHourlyRate().multiply(BigDecimal.valueOf(extra)).multiply(factor)
                .divide(BigDecimal.valueOf(6000), 2, RoundingMode.HALF_UP);
    }

    @Override
    public BookingResponse find(Long id) {
        return BookingResponse.from(get(id));
    }

    @Override
    public List<BookingResponse> search(Long memberId, Long roomId, LocalDate date, BookingStatus status) {
        LocalDateTime from = date == null ? null : date.atStartOfDay();
        LocalDateTime to = date == null ? null : from.plusDays(1);
        return bookings.search(memberId, roomId, from, to, status).stream().map(BookingResponse::from).toList();
    }

    @Override
    public BookingResponse confirm(Long id) {
        return move(get(id), BookingStatus.CONFIRMED, BookingStatus.PENDING);
    }

    @Override
    public BookingResponse complete(Long id) {
        return move(get(id), BookingStatus.COMPLETED, BookingStatus.CONFIRMED);
    }

    @Override
    public BookingResponse cancel(Long id) {
        Booking booking = get(id);
        long left = Duration.between(LocalDateTime.now(clock), booking.getStartTime()).toMinutes();
        BookingResponse result = move(booking, BookingStatus.CANCELLED, BookingStatus.PENDING, BookingStatus.CONFIRMED);
        if (left < 120) {
            throw BusinessException.rule("RN-08", "No se puede cancelar con menos de 2 h");
        }
        if (left >= 1440) {
            return result;
        }
        booking.setCancellationFee(booking.getRoomCost().divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP));
        return BookingResponse.from(booking);
    }

    @Override
    public List<RoomResponse> available(Long locationId, LocalDate date, LocalTime start, LocalTime end, int minCapacity,
            List<Long> equipmentIds) {
        Set<Long> busy = bookings.busyRooms(date.atTime(start), date.atTime(end), ACTIVE);
        return rooms.findByLocationIdAndActiveTrue(locationId).stream()
                .filter(r -> !busy.contains(r.getId()) && r.getCapacity() >= minCapacity)
                .filter(r -> !start.isBefore(r.getLocation().getOpeningTime()) && !end.isAfter(r.getLocation().getClosingTime()))
                .filter(r -> equipmentIds == null
                        || r.getEquipment().stream().map(Equipment::getId).toList().containsAll(equipmentIds))
                .map(RoomResponse::from)
                .toList();
    }

    private Booking get(Long id) {
        return bookings.findById(id).orElseThrow(() -> BusinessException.notFound("La reserva"));
    }

    // RN-09: solo se permiten las transiciones indicadas
    private BookingResponse move(Booking booking, BookingStatus target, BookingStatus... allowed) {
        if (!List.of(allowed).contains(booking.getStatus())) {
            throw BusinessException.rule("RN-09", "Cambio de estado no permitido");
        }
        booking.setStatus(target);
        return BookingResponse.from(booking);
    }
}
