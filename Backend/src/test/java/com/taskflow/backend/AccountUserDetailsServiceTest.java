package com.taskflow.backend;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.taskflow.backend.model.AccountCredentials;
import com.taskflow.backend.model.User;
import com.taskflow.backend.model.UserRole;
import com.taskflow.backend.repository.AccountCredentialsRepository;
import com.taskflow.backend.service.AccountUserDetailsService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

class AccountUserDetailsServiceTest {

    @Test
    void loadsAccountWithEncodedPasswordAndRole() {
        var repository = mock(AccountCredentialsRepository.class);
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        var user = new User("Prueba");
        var account = new AccountCredentials(user, "prueba@example.com", encoder.encode("contraseña-de-prueba"));
        when(repository.findByEmailIgnoreCase("prueba@example.com")).thenReturn(Optional.of(account));

        var details = new AccountUserDetailsService(repository).loadUserByUsername("  PRUEBA@example.com ");

        assertTrue(encoder.matches("contraseña-de-prueba", details.getPassword()));
        assertFalse(encoder.matches("contraseña-incorrecta", details.getPassword()));
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USUARIO")));
    }

    @Test
    void rejectsMissingAccountAndMissingRole() {
        var repository = mock(AccountCredentialsRepository.class);
        var service = new AccountUserDetailsService(repository);
        when(repository.findByEmailIgnoreCase("ausente@example.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("ausente@example.com"));

        var user = mock(User.class);
        when(user.getRole()).thenReturn((UserRole) null);
        var account = new AccountCredentials(user, "sinrol@example.com", "{bcrypt}hash");
        when(repository.findByEmailIgnoreCase("sinrol@example.com")).thenReturn(Optional.of(account));
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("sinrol@example.com"));
    }
}
