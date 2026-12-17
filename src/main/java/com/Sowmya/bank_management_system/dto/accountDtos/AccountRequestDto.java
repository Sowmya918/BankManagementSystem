package com.Sowmya.bank_management_system.dto.accountDtos;

import com.Sowmya.bank_management_system.enums.AccountType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountRequestDto {

    private AccountType accountType;
    private BigDecimal balance;
    private Long customerId;
}
