package org.boi.loanservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.boi.common.model.Loan;
import org.boi.common.model.LoanStatus;
import org.boi.loanservice.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;

    @Transactional
    public Loan createLoanApplication(Loan loanRequest) {
        log.info("Processing loan application for customer: {}", loanRequest.getCustomerId());

        // Generate a random loan number
        loanRequest.setLoanNumber("LOAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        loanRequest.setStatus(LoanStatus.PENDING);
        loanRequest.setRemainingBalance(loanRequest.getLoanAmount()); // Initially same as principal

        return loanRepository.save(loanRequest);
    }

    public List<Loan> getLoansByCustomer(UUID customerId) {
        return loanRepository.findByCustomerId(customerId);
    }

    public Loan getLoanByNumber(String loanNumber) {
        return loanRepository.findByLoanNumber(loanNumber)
                             .orElseThrow(() -> new RuntimeException("Loan not found"));
    }

    @Transactional
    public Loan updateLoanStatus(UUID loanId, LoanStatus newStatus) {
        Loan loan = loanRepository.findById(loanId)
                                  .orElseThrow(() -> new RuntimeException("Loan not found"));

        log.info("Updating Loan {} status from {} to {}", loan.getLoanNumber(), loan.getStatus(), newStatus);
        loan.setStatus(newStatus);
        return loanRepository.save(loan);
    }
}
