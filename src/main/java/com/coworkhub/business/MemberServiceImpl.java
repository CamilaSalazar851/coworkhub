package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import com.coworkhub.presentation.dto.*;
import java.time.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberServiceImpl implements MemberService {

    private final MemberRepository members;
    private final MembershipPlanRepository plans;
    private final BookingRepository bookings;
    private final PasswordEncoder encoder;

    @Override
    public List<MemberResponse> search(String name, MemberStatus status) {
        String pattern = "%" + (name == null ? "" : name.toLowerCase()) + "%";
        return members.search(pattern, status).stream().map(MemberResponse::from).toList();
    }

    @Override
    public MemberResponse find(Long id) {
        return MemberResponse.from(get(id));
    }

    // Crea el miembro y su cuenta al mismo tiempo
    @Override
    public MemberResponse create(MemberRequest req) {
        if (members.existsByDocumentNumber(req.documentNumber()) || members.existsByEmail(req.email())
                || members.existsByAccountUsername(req.username())) {
            throw BusinessException.rule("RN-11", "El documento, email o usuario ya existe");
        }
        UserAccount account = new UserAccount();
        account.setUsername(req.username());
        account.setPassword(encoder.encode(req.password()));
        account.setRole(Role.MEMBER);
        Member member = new Member();
        member.setDocumentNumber(req.documentNumber());
        member.setFullName(req.fullName());
        member.setEmail(req.email());
        member.setPlan(plan(req.planId()));
        member.setAccount(account);
        return MemberResponse.from(members.save(member));
    }

    @Override
    public MemberResponse update(Long id, MemberUpdate req) {
        Member member = get(id);
        if (members.existsByEmailAndIdNot(req.email(), id)) {
            throw BusinessException.rule("RN-11", "El email ya existe");
        }
        member.setFullName(req.fullName());
        member.setEmail(req.email());
        member.setPlan(plan(req.planId()));
        return MemberResponse.from(member);
    }

    @Override
    public MemberResponse changeStatus(Long id, MemberStatus status) {
        Member member = get(id);
        member.setStatus(status);
        return MemberResponse.from(member);
    }

    @Override
    public void delete(Long id) {
        Member member = get(id);
        if (bookings.existsByMemberId(id)) {
            throw BusinessException.rule("RN-12", "El miembro tiene reservas");
        }
        members.delete(member);
    }

    @Override
    public Consumption consumption(Long id, YearMonth month) {
        Member member = get(id);
        LocalDateTime from = month.atDay(1).atStartOfDay();
        double used = bookings.findByMemberIdAndStatusNotAndStartTimeBetween(id, BookingStatus.CANCELLED,
                        from, from.plusMonths(1).minusSeconds(1)).stream()
                .mapToLong(b -> Duration.between(b.getStartTime(), b.getEndTime()).toMinutes())
                .sum() / 60.0;
        double included = member.getPlan().getIncludedHoursPerMonth();
        return new Consumption(month.toString(), included, used, Math.max(0, included - used), Math.max(0, used - included));
    }

    private Member get(Long id) {
        return members.findById(id).orElseThrow(() -> BusinessException.notFound("El miembro"));
    }

    private MembershipPlan plan(Long id) {
        return plans.findById(id).orElseThrow(() -> BusinessException.notFound("El plan"));
    }
}
