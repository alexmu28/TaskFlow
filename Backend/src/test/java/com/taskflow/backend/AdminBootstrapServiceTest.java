package com.taskflow.backend;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.taskflow.backend.model.User;
import com.taskflow.backend.model.UserRole;
import com.taskflow.backend.repository.AccountCredentialsRepository;
import com.taskflow.backend.repository.UserRepository;
import com.taskflow.backend.service.AccountCredentialsService;
import com.taskflow.backend.service.AdminBootstrapService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class AdminBootstrapServiceTest {
    @Test
    void initializesSelectedExistingUser() {
        var credentials = mock(AccountCredentialsRepository.class);
        var users = mock(UserRepository.class);
        var credentialService = mock(AccountCredentialsService.class);
        var jdbc = mock(JdbcTemplate.class);
        var user = new User("Prueba");
        when(users.findById(1L)).thenReturn(Optional.of(user));
        new AdminBootstrapService(credentials, users, credentialService, jdbc)
                .createFirstAdmin(1L, "prueba@example.com", "contraseña-de-prueba");
        assertEquals(UserRole.ADMIN, user.getRole());
        verify(credentialService).registerCredentials(1L, "prueba@example.com", "contraseña-de-prueba");
        verify(users).save(user);
    }

    @Test
    void refusesBootstrapWhenAnyAccountExists() {
        var credentials = mock(AccountCredentialsRepository.class);
        var users = mock(UserRepository.class);
        var credentialService = mock(AccountCredentialsService.class);
        var jdbc = mock(JdbcTemplate.class);
        when(credentials.count()).thenReturn(1L);
        var service = new AdminBootstrapService(credentials, users, credentialService, jdbc);
        assertThrows(IllegalStateException.class,
                () -> service.createFirstAdmin(1L, "prueba@example.com", "contraseña-de-prueba"));
        verifyNoInteractions(users, credentialService);
    }
}
