package com.taskflow.backend.service;

import com.taskflow.backend.model.AccountCredentials;
import com.taskflow.backend.model.User;
import com.taskflow.backend.repository.AccountCredentialsRepository;
import com.taskflow.backend.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountCredentialsService {
    private final AccountCredentialsRepository credentialsRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountCredentialsService(AccountCredentialsRepository credentialsRepository,
                                     UserRepository userRepository,
                                     PasswordEncoder passwordEncoder) {
        this.credentialsRepository = credentialsRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerCredentials(Long userId, String email, String password) {
        if (userId == null || email == null || password == null) {
            throw new IllegalArgumentException("Los datos de acceso son obligatorios");
        }
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        int at = normalizedEmail.indexOf('@');
        if (normalizedEmail.length() > 320 || at <= 0 || at != normalizedEmail.lastIndexOf('@')
                || at == normalizedEmail.length() - 1 || normalizedEmail.contains(" ")) {
            throw new IllegalArgumentException("Correo inválido");
        }
        if (password.codePointCount(0, password.length()) < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres y no superar 72 bytes");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        if (credentialsRepository.existsByUserId(userId)
                || credentialsRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("La cuenta ya existe");
        }
        String passwordHash = passwordEncoder.encode(password);
        credentialsRepository.save(new AccountCredentials(user, normalizedEmail, passwordHash));
    }
}
