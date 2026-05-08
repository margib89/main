package org.boi.accountservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.boi.accountservice.model.AccountResponse;
import org.boi.accountservice.model.CreateAccountRequest;
import org.boi.accountservice.model.UpdateAccountRequest;
import org.boi.accountservice.model.UpdateBalanceRequest;
import org.boi.accountservice.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody CreateAccountRequest request) {
        log.info("Received request to create account for customer: {}", request.getCustomerId());
        AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable String accountNumber,
            @RequestBody UpdateAccountRequest request) {
        log.info("Received request to update account: {}", accountNumber);
        AccountResponse response = accountService.updateAccount(accountNumber, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<String> deleteAccount(@PathVariable String accountNumber) {
        log.info("Received request to delete account: {}", accountNumber);
        accountService.deleteAccount(accountNumber);
        return ResponseEntity.ok("Account deleted successfully");
    }

    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<String> updateBalance(
            @PathVariable String accountNumber,
            @RequestBody UpdateBalanceRequest request) {
        log.info("Received request to update balance for account: {}", accountNumber);
        accountService.updateBalance(accountNumber, request.getAmount());
        return ResponseEntity.ok("Balance updated successfully");
    }

    @GetMapping("/{loanNumber}")
    public ResponseEntity<org.boi.common.model.Loan> getLoanDetails(@PathVariable String loanNumber) {
        log.info("Received request to fetch loan details for loan number: {}", loanNumber);
        return ResponseEntity.ok(accountService.getAccountLoanDetails(loanNumber));
    }
}

