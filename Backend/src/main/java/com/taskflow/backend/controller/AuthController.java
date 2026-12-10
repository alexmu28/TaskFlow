package com.taskflow.backend.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record CsrfResponse(String headerName, String token) {}
    public record SessionResponse(String email, String role) {}

    @GetMapping("/csrf")
    public ResponseEntity<CsrfResponse> csrf(CsrfToken token) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new CsrfResponse(token.getHeaderName(), token.getToken()));
    }

    @GetMapping("/me")
    public ResponseEntity<SessionResponse> me(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(value -> value.equals("ROLE_ADMIN") || value.equals("ROLE_USUARIO"))
                .map(value -> value.substring(5))
                .findFirst().orElse("SIN_ROL");
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new SessionResponse(authentication.getName(), role));
    }
}
