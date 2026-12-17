package com.Sowmya.bank_management_system.dto.LoanPaymentDtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LoanPaymentResponse {

    private Long id;
    private String paymentId;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
}
