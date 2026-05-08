package org.boi.accountservice.client;

import lombok.RequiredArgsConstructor;
import org.boi.common.model.Loan;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class LoanClient {

    private final RestTemplate restTemplate;

    public Loan getLoanDetails(String loanNumber) {
        String url = "http://loan-service/api/v1/loans/" + loanNumber;
        return restTemplate.getForObject(url, Loan.class);
    }
}
