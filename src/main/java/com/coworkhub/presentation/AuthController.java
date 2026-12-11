package com.coworkhub.presentation;

import com.coworkhub.persistence.entity.*;
import com.coworkhub.persistence.repository.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticacion", description = "Inicio de sesion y perfil")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authentication;
    private final UserAccountRepository accounts;
    private final MemberRepository members;
    private final JwtEncoder encoder;
    private final Clock clock;

    public record Login(@NotBlank String username, @NotBlank String password) {
    }

    public record Token(String token) {
    }

    public record Profile(String username, Role role, Long memberId) {
    }

    @PostMapping("/login")
    public Token login(@Valid @RequestBody Login login) {
        authentication.authenticate(new UsernamePasswordAuthenticationToken(login.username(), login.password()));
        Profile profile = profileOf(login.username());
        Instant now = Instant.now(clock);
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .subject(profile.username())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(60)))
                .claim("role", profile.role().name());
        if (profile.memberId() != null) {
            claims.claim("memberId", profile.memberId());
        }
        return new Token(encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue());
    }

    @GetMapping("/perfil")
    public Profile profile(java.security.Principal principal) {
        return profileOf(principal.getName());
    }

    private Profile profileOf(String username) {
        UserAccount account = accounts.findByUsername(username).orElseThrow();
        Long memberId = members.findByAccountUsername(username).map(Member::getId).orElse(null);
        return new Profile(username, account.getRole(), memberId);
    }
}
