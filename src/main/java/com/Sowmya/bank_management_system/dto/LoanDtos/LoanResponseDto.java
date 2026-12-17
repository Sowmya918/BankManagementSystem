package com.Sowmya.bank_management_system.dto.LoanDtos;

import com.Sowmya.bank_management_system.enums.LoanStatus;
import com.Sowmya.bank_management_system.enums.LoanType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LoanResponseDto {

    private Long id;
    private String loanNumber;
    private LoanType loanType;
    private BigDecimal amount;
    private BigDecimal interestRate;
    private Integer tenure;
    private BigDecimal outstandingAmount;
    private LoanStatus status;
    private LocalDateTime appliedAt;
    private LocalDateTime approvedAt;
}
