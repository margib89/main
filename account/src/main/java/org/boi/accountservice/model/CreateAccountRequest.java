package org.boi.accountservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {
    private UUID customerId;
    private AccountType accountType;
    private BigDecimal balance;
    private String currencyCode;
}

