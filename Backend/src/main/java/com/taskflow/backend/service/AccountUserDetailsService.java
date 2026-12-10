package com.taskflow.backend.service;

import com.taskflow.backend.model.AccountCredentials;
import com.taskflow.backend.model.UserRole;
import com.taskflow.backend.repository.AccountCredentialsRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountUserDetailsService implements UserDetailsService {
    private final AccountCredentialsRepository credentialsRepository;

    public AccountUserDetailsService(AccountCredentialsRepository credentialsRepository) {
        this.credentialsRepository = credentialsRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException("Credenciales inválidas");
        }
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        AccountCredentials account = credentialsRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
        UserRole role = account.getUser().getRole();
        if (role == null) {
            throw new UsernameNotFoundException("Credenciales inválidas");
        }
        return org.springframework.security.core.userdetails.User.withUsername(normalizedEmail)
                .password(account.getPasswordHash())
                .authorities("ROLE_" + role.name())
                .build();
    }
}
