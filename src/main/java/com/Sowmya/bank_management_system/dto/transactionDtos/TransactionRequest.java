package com.Sowmya.bank_management_system.dto.transactionDtos;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class TransactionRequest {

    private String accountNumber;

    private BigDecimal amount;
}
