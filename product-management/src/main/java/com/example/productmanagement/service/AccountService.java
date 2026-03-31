package com.example.productmanagement.service;

import com.example.productmanagement.model.Account;
import com.example.productmanagement.model.Role;
import com.example.productmanagement.repository.AccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service class for managing accounts.
 */
@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Get all accounts.
     * @return List of all accounts
     */
    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    /**
     * Find an account by username.
     * @param username the username
     * @return Optional containing the account if found
     */
    @Transactional(readOnly = true)
    public Optional<Account> findByUsername(String username) {
        return accountRepository.findById(username);
    }

    /**
     * Find an account by email.
     * @param email the email
     * @return Optional containing the account if found
     */
    @Transactional(readOnly = true)
    public Optional<Account> findByEmail(String email) {
        return accountRepository.findByEmail(email);
    }

    /**
     * Check if a username exists.
     * @param username the username to check
     * @return true if exists
     */
    public boolean existsByUsername(String username) {
        return accountRepository.existsByUsername(username);
    }

    /**
     * Check if an email exists.
     * @param email the email to check
     * @return true if exists
     */
    public boolean existsByEmail(String email) {
        return accountRepository.findByEmail(email).isPresent();
    }

    /**
     * Create a new account with encoded password.
     * @param account the account to create
     * @return the saved account
     */
    public Account createAccount(Account account) {
        // Encode password before saving
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        account.setEnabled(true);
        return accountRepository.save(account);
    }

    /**
     * Update an existing account.
     * @param account the account to update
     * @return the updated account
     */
    public Account updateAccount(Account account) {
        Optional<Account> existingAccount = accountRepository.findById(account.getUsername());
        if (existingAccount.isPresent()) {
            Account updated = existingAccount.get();
            updated.setFullName(account.getFullName());
            updated.setEmail(account.getEmail());
            // Don't update password if it's null or empty
            if (account.getPassword() != null && !account.getPassword().isEmpty()) {
                updated.setPassword(passwordEncoder.encode(account.getPassword()));
            }
            return accountRepository.save(updated);
        }
        return null;
    }

    /**
     * Update account roles.
     * @param username the username
     * @param roles the new roles
     * @return the updated account
     */
    public Account updateRoles(String username, Set<Role> roles) {
        return accountRepository.findById(username)
                .map(account -> {
                    account.setRoles(roles);
                    return accountRepository.save(account);
                })
                .orElse(null);
    }

    /**
     * Enable or disable an account.
     * @param username the username
     * @param enabled the enabled status
     * @return the updated account
     */
    public Account setEnabled(String username, boolean enabled) {
        return accountRepository.findById(username)
                .map(account -> {
                    account.setEnabled(enabled);
                    return accountRepository.save(account);
                })
                .orElse(null);
    }

    /**
     * Delete an account by username.
     * @param username the username
     */
    public void deleteByUsername(String username) {
        accountRepository.deleteById(username);
    }
}
