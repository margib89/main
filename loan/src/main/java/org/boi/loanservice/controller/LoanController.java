package org.boi.loanservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.boi.common.model.Loan;
import org.boi.loanservice.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Slf4j
public class LoanController {

    private final LoanService loanService;

    // Apply for a loan
    @PostMapping("/apply")
    public ResponseEntity<Loan> applyForLoan(@RequestBody Loan loan) {
        log.info("Received request to apply for loan for customer: {}", loan.getCustomerId());
        return new ResponseEntity<>(loanService.createLoanApplication(loan), HttpStatus.CREATED);
    }

    // Get all loans for a customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Loan>> getCustomerLoans(@PathVariable UUID customerId) {
        log.info("Received request to fetch all loans for customer: {}", customerId);
        return ResponseEntity.ok(loanService.getLoansByCustomer(customerId));
    }

    // Get specific loan details
    @GetMapping("/{loanNumber}")
    public ResponseEntity<Loan> getLoanDetails(@PathVariable String loanNumber) {
        log.info("Received request to fetch loan details for loan number: {}", loanNumber);
        return ResponseEntity.ok(loanService.getLoanByNumber(loanNumber));
    }
}
