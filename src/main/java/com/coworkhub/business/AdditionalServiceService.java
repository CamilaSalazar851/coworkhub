package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import org.springframework.data.jpa.repository.JpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdditionalServiceService extends AbstractCrudService<AdditionalService, ServiceRequest, ServiceResponse> {

    private final AdditionalServiceRepository repo;
    private final BookingItemRepository items;

    @Override
    protected JpaRepository<AdditionalService, Long> repository() {
        return repo;
    }

    @Override
    protected AdditionalService newEntity() {
        return new AdditionalService();
    }

    @Override
    protected void apply(AdditionalService e, ServiceRequest r, Long id) {
        unique(repo.existsByNameIgnoreCaseAndIdNot(r.name(), id));
        e.setName(r.name());
        e.setUnitPrice(r.unitPrice());
    }

    @Override
    protected ServiceResponse toResponse(AdditionalService e) {
        return new ServiceResponse(e.getId(), e.getName(), e.getUnitPrice());
    }

    @Override
    protected boolean inUse(Long id) {
        return items.existsByServiceId(id);
    }
}
