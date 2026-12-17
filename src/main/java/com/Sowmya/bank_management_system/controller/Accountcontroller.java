package com.Sowmya.bank_management_system.controller;

import com.Sowmya.bank_management_system.dto.accountDtos.AccountRequestDto;
import com.Sowmya.bank_management_system.dto.accountDtos.AccountResponseDto;
import com.Sowmya.bank_management_system.enums.AccountStatus;
import com.Sowmya.bank_management_system.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class Accountcontroller {

    private final AccountService accountService;

//    @PostMapping
//    public ResponseEntity<AccountResponseDto> createAccount(
//            @RequestBody @Valid AccountRequestDto requestDto) {
//
//        return accountService.createAccount(requestDto);
//    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDto> findById(
            @PathVariable Long id) {

        return accountService.findById(id);
    }

    @GetMapping("/number")
    public ResponseEntity<AccountResponseDto> findByAccountNumber(
            @RequestHeader String accountNumber) {

        return accountService.findByAccountNumber(accountNumber);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AccountResponseDto>> findByCustomerId(
            @PathVariable Long customerId) {

        return accountService.findByCustomerId(customerId);
    }

    @GetMapping("/all")
    public ResponseEntity<List<AccountResponseDto>> findAll() {

        return ResponseEntity.ok(accountService.findAll());
    }

    @PutMapping
    public ResponseEntity<AccountResponseDto> updateStatus(
            @RequestHeader String accountNumber,
            @RequestParam AccountStatus status) {

        return accountService.updateStatus(accountNumber, status);
    }

    @DeleteMapping
    public ResponseEntity<AccountResponseDto> closeAccount(
            @RequestHeader String accountNumber) {

        return ResponseEntity.ok(
                accountService.closeAccount(accountNumber)
        );
    }
}
