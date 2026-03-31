package com.example.productmanagement.repository;

import com.example.productmanagement.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Account entity.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    /**
     * Find an account by username.
     * @param username the username
     * @return Optional containing the account if found
     */
    @Override
    Optional<Account> findById(String username);

    /**
     * Check if a username exists.
     * @param username the username to check
     * @return true if exists
     */
    boolean existsByUsername(String username);

    /**
     * Find account by email.
     * @param email the email
     * @return Optional containing the account if found
     */
    Optional<Account> findByEmail(String email);
}
