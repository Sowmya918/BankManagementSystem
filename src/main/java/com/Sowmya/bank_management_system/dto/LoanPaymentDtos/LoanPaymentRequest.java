package com.Sowmya.bank_management_system.dto.LoanPaymentDtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanPaymentRequest {

    private String loanNumber;

    private BigDecimal amount;
}
