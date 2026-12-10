package com.taskflow.backend;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.taskflow.backend.model.AccountCredentials;
import com.taskflow.backend.model.User;
import com.taskflow.backend.repository.AccountCredentialsRepository;
import com.taskflow.backend.repository.UserRepository;
import com.taskflow.backend.service.AccountCredentialsService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

class AccountCredentialsServiceTest {

    @Test
    void savesOnlyEncodedPasswordAndNormalizesEmail() {
        var credentials = mock(AccountCredentialsRepository.class);
        var users = mock(UserRepository.class);
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        var user = new User("Prueba");
        when(users.findById(1L)).thenReturn(Optional.of(user));
        var service = new AccountCredentialsService(credentials, users, encoder);
        String password = "contraseña-de-prueba";

        service.registerCredentials(1L, "  PRUEBA@example.com  ", password);

        var captor = ArgumentCaptor.forClass(AccountCredentials.class);
        verify(credentials).save(captor.capture());
        verify(credentials).existsByEmailIgnoreCase("prueba@example.com");
        String hash = captor.getValue().getPasswordHash();
        assertNotEquals(password, hash);
        assertTrue(encoder.matches(password, hash));
        assertFalse(encoder.matches("contraseña-incorrecta", hash));
    }

    @Test
    void rejectsExistingAccountWithoutSaving() {
        var credentials = mock(AccountCredentialsRepository.class);
        var users = mock(UserRepository.class);
        var encoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        when(users.findById(1L)).thenReturn(Optional.of(new User("Prueba")));
        when(credentials.existsByUserId(1L)).thenReturn(true);
        var service = new AccountCredentialsService(credentials, users, encoder);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerCredentials(1L, "prueba@example.com", "contraseña-de-prueba"));
        verify(credentials, never()).save(any());
        verifyNoInteractions(encoder);
    }

    @Test
    void rejectsInvalidEmailAndShortPassword() {
        var credentials = mock(AccountCredentialsRepository.class);
        var users = mock(UserRepository.class);
        var encoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        var service = new AccountCredentialsService(credentials, users, encoder);

        assertThrows(IllegalArgumentException.class,
                () -> service.registerCredentials(1L, "correo-invalido", "contraseña-de-prueba"));
        assertThrows(IllegalArgumentException.class,
                () -> service.registerCredentials(1L, "prueba@example.com", "corta"));
        verifyNoInteractions(credentials, users, encoder);
    }
}
