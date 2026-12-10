package com.taskflow.backend.repository;

import com.taskflow.backend.model.AccountCredentials;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountCredentialsRepository extends JpaRepository<AccountCredentials, Long> {
    boolean existsByUserId(Long userId);
    boolean existsByEmailIgnoreCase(String email);
    Optional<AccountCredentials> findByEmailIgnoreCase(String email);
}
