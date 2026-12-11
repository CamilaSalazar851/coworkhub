package com.coworkhub.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import lombok.*;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private LocalDateTime startTime;
    @Column(nullable = false) private LocalDateTime endTime;
    @Column(nullable = false) private int attendees;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private BookingStatus status = BookingStatus.PENDING;
    @Column(nullable = false) private BigDecimal roomCost = BigDecimal.ZERO;
    @Column(nullable = false) private BigDecimal servicesCost = BigDecimal.ZERO;
    @Column(nullable = false) private BigDecimal totalCost = BigDecimal.ZERO;
    @Column(nullable = false) private BigDecimal cancellationFee = BigDecimal.ZERO;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "room_id") private Room room;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "member_id") private Member member;
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true) private List<BookingItem> items = new ArrayList<>();
}
