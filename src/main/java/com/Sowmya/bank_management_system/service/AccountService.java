package com.Sowmya.bank_management_system.service;



import com.Sowmya.bank_management_system.dto.accountDtos.AccountRequestDto;
import com.Sowmya.bank_management_system.dto.accountDtos.AccountResponseDto;
import com.Sowmya.bank_management_system.enums.AccountStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface AccountService {
    ResponseEntity<AccountResponseDto> createAccount(AccountRequestDto requestDto);

    ResponseEntity<AccountResponseDto> findById(Long id);

    ResponseEntity<AccountResponseDto> findByAccountNumber(String accountNumber);

    ResponseEntity<List<AccountResponseDto>> findByCustomerId(Long customerId);

    List<AccountResponseDto> findAll();

    ResponseEntity<AccountResponseDto> updateStatus(String accountNumber, AccountStatus status);

    AccountResponseDto closeAccount(String accountNumber);
}
