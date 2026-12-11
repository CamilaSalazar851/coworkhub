package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import org.springframework.data.jpa.repository.JpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlanService extends AbstractCrudService<MembershipPlan, PlanRequest, PlanResponse> {

    private final MembershipPlanRepository repo;
    private final MemberRepository members;

    @Override
    protected JpaRepository<MembershipPlan, Long> repository() {
        return repo;
    }

    @Override
    protected MembershipPlan newEntity() {
        return new MembershipPlan();
    }

    @Override
    protected void apply(MembershipPlan e, PlanRequest r, Long id) {
        unique(repo.existsByNameIgnoreCaseAndIdNot(r.name(), id));
        e.setName(r.name());
        e.setIncludedHoursPerMonth(r.includedHoursPerMonth());
        e.setOverageDiscount(r.overageDiscount());
        e.setMaxActiveBookings(r.maxActiveBookings());
    }

    @Override
    protected PlanResponse toResponse(MembershipPlan e) {
        return new PlanResponse(e.getId(), e.getName(), e.getIncludedHoursPerMonth(), e.getOverageDiscount(), e.getMaxActiveBookings());
    }

    @Override
    protected boolean inUse(Long id) {
        return members.existsByPlanId(id);
    }
}
