package com.coworkhub.business;

import com.coworkhub.persistence.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountDetailsService implements UserDetailsService {

    private final UserAccountRepository accounts;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return accounts.findByUsername(username)
                .map(a -> User.withUsername(a.getUsername()).password(a.getPassword()).roles(a.getRole().name()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}
