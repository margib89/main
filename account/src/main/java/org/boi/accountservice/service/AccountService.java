package org.boi.accountservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.boi.accountservice.client.LoanClient;
import org.boi.accountservice.exception.InsufficientFundsException;
import org.boi.accountservice.model.Account;
import org.boi.accountservice.model.AccountResponse;
import org.boi.accountservice.model.AccountStatus;
import org.boi.accountservice.model.CreateAccountRequest;
import org.boi.accountservice.model.UpdateAccountRequest;
import org.boi.accountservice.repository.AccountRepository;
import org.boi.common.model.Loan;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {
    private final AccountRepository accountRepository;
    private final LoanClient loanClient;

    @Transactional
    public void updateBalance(String accountNumber, BigDecimal amount) {
        log.info("Starting balance update for account: {} with amount: {}", accountNumber, amount);

        // Use the locked method to prevent race conditions
        Account account = accountRepository.findByAccountNumberWithLock(accountNumber)
                                           .orElseThrow(() -> {
                                               log.error("Account not found: {}", accountNumber);
                                               return new RuntimeException("Account not found");
                                           });

        log.debug("Found account: {} with current balance: {}", accountNumber, account.getBalance());

        BigDecimal newBalance = account.getBalance().add(amount);
        log.debug("Calculated new balance: {} for account: {}", newBalance, accountNumber);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            log.error("Insufficient funds for account: {}. Required balance: {}, current balance: {}",
                    accountNumber, newBalance, account.getBalance());
            throw new InsufficientFundsException("Insufficient funds");
        }

        account.setBalance(newBalance);
        accountRepository.save(account);
        log.info("Balance updated successfully for account: {}. New balance: {}", accountNumber, newBalance);
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        log.info("Creating new account for customer: {} of type: {}", request.getCustomerId(), request.getAccountType());

        String accountNumber = generateAccountNumber();

        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getBalance() != null ? request.getBalance() : BigDecimal.ZERO);
        account.setAvailableBalance(request.getBalance() != null ? request.getBalance() : BigDecimal.ZERO);
        account.setCurrencyCode(request.getCurrencyCode() != null ? request.getCurrencyCode() : "USD");
        account.setStatus(AccountStatus.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());

        Account savedAccount = accountRepository.save(account);
        log.info("Account created successfully. Account number: {}", accountNumber);

        return mapToResponse(savedAccount);
    }

    @Transactional
    public AccountResponse updateAccount(String accountNumber, UpdateAccountRequest request) {
        log.info("Updating account: {}", accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                                           .orElseThrow(() -> {
                                               log.error("Account not found: {}", accountNumber);
                                               return new RuntimeException("Account not found");
                                           });

        if (request.getStatus() != null) {
            account.setStatus(request.getStatus());
            log.debug("Account status updated to: {} for account: {}", request.getStatus(), accountNumber);
        }

        if (request.getAvailableBalance() != null) {
            account.setAvailableBalance(request.getAvailableBalance());
            log.debug("Available balance updated to: {} for account: {}", request.getAvailableBalance(), accountNumber);
        }

        if (request.getCurrencyCode() != null) {
            account.setCurrencyCode(request.getCurrencyCode());
            log.debug("Currency code updated to: {} for account: {}", request.getCurrencyCode(), accountNumber);
        }

        account.setUpdatedAt(LocalDateTime.now());
        Account updatedAccount = accountRepository.save(account);
        log.info("Account updated successfully: {}", accountNumber);

        return mapToResponse(updatedAccount);
    }

    @Transactional
    public void deleteAccount(String accountNumber) {
        log.info("Deleting account: {}", accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                                           .orElseThrow(() -> {
                                               log.error("Account not found: {}", accountNumber);
                                               return new RuntimeException("Account not found");
                                           });

        accountRepository.delete(account);
        log.info("Account deleted successfully: {}", accountNumber);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountDetails(String accountNumber) {
        log.info("Fetching account details for account: {}", accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                                           .orElseThrow(() -> {
                                               log.error("Account not found: {}", accountNumber);
                                               return new RuntimeException("Account not found");
                                           });

        log.debug("Account found: {}. Returning account details", accountNumber);
        return mapToResponse(account);
    }

    @Transactional(readOnly = true)
    public Loan getAccountLoanDetails(String loanNumber) {
        log.info("Fetching loan details for loan number: {}", loanNumber);

        try {
            Loan loan = loanClient.getLoanDetails(loanNumber);
            log.info("Loan details fetched successfully for loan number: {}", loanNumber);
            return loan;
        } catch (Exception e) {
            log.error("Error fetching loan details for loan number: {}. Error: {}", loanNumber, e.getMessage());
            throw new RuntimeException("Failed to fetch loan details: " + e.getMessage());
        }
    }

    private String generateAccountNumber() {
        return "ACC" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                              .id(account.getId())
                              .accountNumber(account.getAccountNumber())
                              .customerId(account.getCustomerId())
                              .accountType(account.getAccountType())
                              .balance(account.getBalance())
                              .availableBalance(account.getAvailableBalance())
                              .currencyCode(account.getCurrencyCode())
                              .status(account.getStatus())
                              .createdAt(account.getCreatedAt())
                              .updatedAt(account.getUpdatedAt())
                              .build();
    }
}
