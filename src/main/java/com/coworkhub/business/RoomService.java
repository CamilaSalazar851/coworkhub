package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import org.springframework.data.jpa.repository.JpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RoomService extends AbstractCrudService<Room, RoomRequest, RoomDetail> {

    private final RoomRepository repo;
    private final LocationRepository locations;
    private final EquipmentRepository equipment;
    private final BookingRepository bookings;

    @Override
    protected JpaRepository<Room, Long> repository() {
        return repo;
    }

    @Override
    protected Room newEntity() {
        return new Room();
    }

    @Override
    protected void apply(Room e, RoomRequest r, Long id) {
        unique(repo.existsByLocationIdAndNameIgnoreCaseAndIdNot(r.locationId(), r.name(), id));
        e.setLocation(locations.findById(r.locationId()).orElseThrow(() -> BusinessException.notFound("La sede")));
        e.setEquipment(new HashSet<>(equipment.findAllById(r.equipmentIds() == null ? Set.of() : r.equipmentIds())));
        e.setActive(r.active() == null || r.active());
        e.setName(r.name());
        e.setType(r.type());
        e.setCapacity(r.capacity());
        e.setHourlyRate(r.hourlyRate());
    }

    @Override
    protected RoomDetail toResponse(Room e) {
        return new RoomDetail(e.getId(), e.getName(), e.getType(), e.getCapacity(), e.getHourlyRate(), e.isActive(),
                e.getLocation().getId(), e.getEquipment().stream().map(Equipment::getId).toList());
    }

    @Override
    protected boolean inUse(Long id) {
        return bookings.existsByRoomId(id);
    }

    @Override
    protected List<Room> findAll(Long locationId) {
        return locationId == null ? repo.findAll() : repo.findByLocationId(locationId);
    }
}
