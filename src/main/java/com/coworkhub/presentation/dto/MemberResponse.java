package com.coworkhub.presentation.dto;

import com.coworkhub.persistence.entity.*;

public record MemberResponse(Long id, String documentNumber, String fullName, String email, MemberStatus status, Long planId) {
    public static MemberResponse from(Member m) {
        return new MemberResponse(m.getId(), m.getDocumentNumber(), m.getFullName(), m.getEmail(), m.getStatus(),
                m.getPlan().getId());
    }
}
