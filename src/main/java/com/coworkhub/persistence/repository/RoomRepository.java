package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.*;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.id = :id")
    Optional<Room> lockById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"location", "equipment"})
    List<Room> findByLocationIdAndActiveTrue(Long locationId);

    boolean existsByLocationId(Long locationId);
    boolean existsByEquipmentId(Long equipmentId);
    boolean existsByLocationIdAndNameIgnoreCaseAndIdNot(Long locationId, String name, Long id);
    List<Room> findByLocationId(Long locationId);
}
