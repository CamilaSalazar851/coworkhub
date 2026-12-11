package com.coworkhub.business;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

// Pruebas de las reglas de negocio con la hora congelada (sin base de datos)
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BookingServiceTest {

    // "Ahora" es el 3 de junio de 2030 a las 13:00
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2030-06-03T13:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.of(2030, 6, 3, 13, 0);

    @Mock BookingRepository bookings;
    @Mock RoomRepository rooms;
    @Mock MemberRepository members;
    @Mock AdditionalServiceRepository services;

    private BookingServiceImpl service;
    private Room room;
    private Member member;

    @BeforeEach
    void setUp() {
        service = new BookingServiceImpl(bookings, rooms, members, services, CLOCK);
        Location location = new Location();
        location.setOpeningTime(LocalTime.of(7, 0));
        location.setClosingTime(LocalTime.of(20, 0));
        room = new Room();
        room.setId(1L);
        room.setCapacity(8);
        room.setHourlyRate(new BigDecimal("40000"));
        room.setLocation(location);
        MembershipPlan plan = new MembershipPlan();
        plan.setIncludedHoursPerMonth(10);
        plan.setOverageDiscount(new BigDecimal("20"));
        plan.setMaxActiveBookings(3);
        member = new Member();
        member.setId(1L);
        member.setPlan(plan);
        when(rooms.lockById(1L)).thenReturn(Optional.of(room));
        when(members.findById(1L)).thenReturn(Optional.of(member));
        when(bookings.busyRooms(any(), any(), any())).thenReturn(Set.of());
        when(bookings.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    private BookingRequest request(LocalDateTime start, int minutes, List<BookingRequest.Item> items) {
        return new BookingRequest(1L, 1L, start, start.plusMinutes(minutes), 2, items);
    }

    private LocalDateTime tomorrowAt(int hour) {
        return NOW.toLocalDate().plusDays(1).atTime(hour, 0);
    }

    private void assertRule(Runnable action, String code) {
        assertThatThrownBy(action::run).isInstanceOf(BusinessException.class).extracting("codigo").isEqualTo(code);
    }

    @Test
    void createsBookingWithServicesCost() {
        AdditionalService coffee = new AdditionalService();
        coffee.setUnitPrice(new BigDecimal("3000"));
        when(services.findById(1L)).thenReturn(Optional.of(coffee));
        BookingResponse r = service.create(request(tomorrowAt(10), 120, List.of(new BookingRequest.Item(1L, 2))));
        assertThat(r.status()).isEqualTo(BookingStatus.PENDING);
        assertThat(r.roomCost()).isEqualByComparingTo("0");
        assertThat(r.totalCost()).isEqualByComparingTo("6000");
    }

    @Test
    void rejectsOverlap() {
        when(bookings.busyRooms(any(), any(), any())).thenReturn(Set.of(1L));
        assertRule(() -> service.create(request(tomorrowAt(10), 120, null)), "RN-01");
    }

    @Test
    void rejectsInvalidDuration() {
        assertRule(() -> service.create(request(tomorrowAt(10), 45, null)), "RN-02");
    }

    @Test
    void rejectsOutsideOpeningHours() {
        assertRule(() -> service.create(request(tomorrowAt(5), 60, null)), "RN-03");
    }

    @Test
    void rejectsSuspendedMember() {
        member.setStatus(MemberStatus.SUSPENDED);
        assertRule(() -> service.create(request(tomorrowAt(10), 60, null)), "RN-05");
    }

    @Test
    void chargesExtraHoursWithDiscount() {
        member.getPlan().setIncludedHoursPerMonth(1);
        // 2 h reservadas, 1 h incluida: 1 h x 40000 con 20 % de descuento
        BookingResponse r = service.create(request(tomorrowAt(10), 120, null));
        assertThat(r.roomCost()).isEqualByComparingTo("32000");
    }

    private Booking bookingStartingIn(long hours) {
        Booking b = new Booking();
        b.setRoom(room);
        b.setMember(member);
        b.setStatus(BookingStatus.CONFIRMED);
        b.setStartTime(NOW.plusHours(hours));
        b.setEndTime(NOW.plusHours(hours + 2));
        b.setRoomCost(new BigDecimal("40000"));
        when(bookings.findById(5L)).thenReturn(Optional.of(b));
        return b;
    }

    @Test
    void cancelWith30HoursHasNoFee() {
        bookingStartingIn(30);
        BookingResponse r = service.cancel(5L);
        assertThat(r.status()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(r.cancellationFee()).isEqualByComparingTo("0");
    }

    @Test
    void cancelWith5HoursChargesHalf() {
        bookingStartingIn(5);
        assertThat(service.cancel(5L).cancellationFee()).isEqualByComparingTo("20000");
    }

    @Test
    void cancelWith1HourIsRejected() {
        bookingStartingIn(1);
        assertRule(() -> service.cancel(5L), "RN-08");
    }

    @Test
    void cannotConfirmCancelledBooking() {
        bookingStartingIn(30).setStatus(BookingStatus.CANCELLED);
        assertRule(() -> service.confirm(5L), "RN-09");
    }
}
