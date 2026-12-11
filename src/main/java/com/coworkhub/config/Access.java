package com.coworkhub.config;

import com.coworkhub.persistence.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Comprueba que un miembro solo toque lo suyo
@Component("access")
@RequiredArgsConstructor
public class Access {

    private final BookingRepository bookings;

    public boolean member(Long memberId, Authentication auth) {
        if (!(auth instanceof JwtAuthenticationToken token) || memberId == null) {
            return false;
        }
        Number own = token.getToken().getClaim("memberId");
        return own != null && own.longValue() == memberId;
    }

    @Transactional(readOnly = true)
    public boolean booking(Long bookingId, Authentication auth) {
        return bookings.findById(bookingId).map(b -> member(b.getMember().getId(), auth)).orElse(false);
    }
}
