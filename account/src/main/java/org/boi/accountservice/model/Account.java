package org.boi.accountservice.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String accountNumber;

    @Column(nullable = false)
    private UUID customerId; // Link to Customer Service

    @Enumerated(EnumType.STRING)
    private AccountType accountType; // SAVINGS, CHECKING

    @Column(precision = 19, scale = 4)
    private BigDecimal balance;

    @Column(precision = 19, scale = 4)
    private BigDecimal availableBalance;

    @Column(length = 3)
    private String currencyCode; // USD, EUR

    @Enumerated(EnumType.STRING)
    private AccountStatus status; // ACTIVE, FROZEN

    @Version
    private Long version; // For optimistic locking/concurrency

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

