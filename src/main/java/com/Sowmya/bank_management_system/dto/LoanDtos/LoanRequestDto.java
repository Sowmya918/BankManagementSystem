package com.Sowmya.bank_management_system.dto.LoanDtos;

import com.Sowmya.bank_management_system.enums.LoanType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanRequestDto {

    private LoanType loanType;
    private BigDecimal amount;
    private BigDecimal interestRate;
    private Integer tenure;
    private Long customerId;
}
