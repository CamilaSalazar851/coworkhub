package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import org.springframework.data.jpa.repository.JpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EquipmentService extends AbstractCrudService<Equipment, EquipmentRequest, EquipmentResponse> {

    private final EquipmentRepository repo;
    private final RoomRepository rooms;

    @Override
    protected JpaRepository<Equipment, Long> repository() {
        return repo;
    }

    @Override
    protected Equipment newEntity() {
        return new Equipment();
    }

    @Override
    protected void apply(Equipment e, EquipmentRequest r, Long id) {
        unique(repo.existsByNameIgnoreCaseAndIdNot(r.name(), id));
        e.setName(r.name());
    }

    @Override
    protected EquipmentResponse toResponse(Equipment e) {
        return new EquipmentResponse(e.getId(), e.getName());
    }

    @Override
    protected boolean inUse(Long id) {
        return rooms.existsByEquipmentId(id);
    }
}
