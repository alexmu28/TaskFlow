package com.taskflow.backend.service;

import com.taskflow.backend.model.User;
import com.taskflow.backend.model.UserRole;
import com.taskflow.backend.repository.AccountCredentialsRepository;
import com.taskflow.backend.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminBootstrapService {
    private final AccountCredentialsRepository credentialsRepository;
    private final UserRepository userRepository;
    private final AccountCredentialsService credentialsService;
    private final JdbcTemplate jdbcTemplate;

    public AdminBootstrapService(AccountCredentialsRepository credentialsRepository,
                                 UserRepository userRepository,
                                 AccountCredentialsService credentialsService,
                                 JdbcTemplate jdbcTemplate) {
        this.credentialsRepository = credentialsRepository;
        this.userRepository = userRepository;
        this.credentialsService = credentialsService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void createFirstAdmin(Long userId, String email, String password) {
        jdbcTemplate.execute("SELECT pg_advisory_xact_lock(781250401)");
        if (credentialsRepository.count() != 0) {
            throw new IllegalStateException("Ya existen cuentas de acceso; no se puede inicializar otra vez");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        credentialsService.registerCredentials(userId, email, password);
        user.setRole(UserRole.ADMIN);
        userRepository.save(user);
    }
}
