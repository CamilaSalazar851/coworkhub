package com.coworkhub.business;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.presentation.dto.*;
import java.time.YearMonth;
import java.util.List;

public interface MemberService {
    List<MemberResponse> search(String name, MemberStatus status);
    MemberResponse find(Long id);
    MemberResponse create(MemberRequest request);
    MemberResponse update(Long id, MemberUpdate request);
    MemberResponse changeStatus(Long id, MemberStatus status);
    void delete(Long id);
    Consumption consumption(Long id, YearMonth month);
}
