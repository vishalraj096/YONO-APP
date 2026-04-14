package com.app.yono_app.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByAccountNumber(String accountNumber);

    Optional<UserAccount> findByUsernameAndActiveTrue(String username);

    Optional<UserAccount> findByEmailAndActiveTrue(String email);

    Optional<UserAccount> findByAccountNumberAndActiveTrue(String accountNumber);
}

