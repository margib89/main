package org.boi.common.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loans")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String loanNumber;

    private UUID customerId;

    @Enumerated(EnumType.STRING)
    private LoanType loanType; // PERSONAL, HOME, AUTO

    private BigDecimal loanAmount;       // Total amount borrowed
    private BigDecimal interestRate;     // Annual interest rate (e.g., 5.5)
    private Integer termMonths;          // Duration of loan

    private BigDecimal remainingBalance; // Amount left to pay back

    @Enumerated(EnumType.STRING)
    private LoanStatus status; // PENDING, APPROVED, ACTIVE, REPAID, REJECTED

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Version
    private Long version;
}


