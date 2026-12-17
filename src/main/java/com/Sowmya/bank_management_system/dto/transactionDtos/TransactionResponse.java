package com.Sowmya.bank_management_system.dto.transactionDtos;

import com.Sowmya.bank_management_system.entity.Account;
import com.Sowmya.bank_management_system.enums.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponse {

    private Long id;
    private String transactionId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfterTransaction;
    private String description;
    private LocalDateTime createdAt;
    private Account account;
}
