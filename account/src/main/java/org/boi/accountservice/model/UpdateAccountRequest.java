package org.boi.accountservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccountRequest {
    private AccountStatus status;
    private BigDecimal availableBalance;
    private String currencyCode;
}

