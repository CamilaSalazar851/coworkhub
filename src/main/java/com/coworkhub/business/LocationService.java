package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import org.springframework.data.jpa.repository.JpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocationService extends AbstractCrudService<Location, LocationRequest, LocationResponse> {

    private final LocationRepository repo;
    private final RoomRepository rooms;

    @Override
    protected JpaRepository<Location, Long> repository() {
        return repo;
    }

    @Override
    protected Location newEntity() {
        return new Location();
    }

    @Override
    protected void apply(Location e, LocationRequest r, Long id) {
        e.setName(r.name());
        e.setCity(r.city());
        e.setAddress(r.address());
        e.setOpeningTime(r.openingTime());
        e.setClosingTime(r.closingTime());
    }

    @Override
    protected LocationResponse toResponse(Location e) {
        return new LocationResponse(e.getId(), e.getName(), e.getCity(), e.getAddress(), e.getOpeningTime(), e.getClosingTime());
    }

    @Override
    protected boolean inUse(Long id) {
        return rooms.existsByLocationId(id);
    }
}
