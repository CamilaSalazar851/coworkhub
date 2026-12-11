package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("select b.room.id from Booking b where b.status in :active and b.startTime < :end and b.endTime > :start")
    Set<Long> busyRooms(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("active") List<BookingStatus> active);

    boolean existsByMemberId(Long memberId);

    long countByMemberIdAndStatusInAndStartTimeAfter(Long memberId, List<BookingStatus> status, LocalDateTime now);

    List<Booking> findByMemberIdAndStatusNotAndStartTimeBetween(Long memberId, BookingStatus status, LocalDateTime from, LocalDateTime to);

    @Query("""
        select b from Booking b
        where (:memberId is null or b.member.id = :memberId)
          and (:roomId is null or b.room.id = :roomId)
          and (:from is null or b.startTime >= :from)
          and (:to is null or b.startTime < :to)
          and (:status is null or b.status = :status)
        order by b.startTime""")
    List<Booking> search(@Param("memberId") Long memberId, @Param("roomId") Long roomId,
            @Param("from") LocalDateTime from, @Param("to") LocalDateTime to, @Param("status") BookingStatus status);

    boolean existsByRoomId(Long roomId);
}
