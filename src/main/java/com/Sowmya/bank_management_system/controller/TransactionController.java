package com.Sowmya.bank_management_system.controller;

import com.Sowmya.bank_management_system.dto.transactionDtos.TransactionRequest;
import com.Sowmya.bank_management_system.dto.transactionDtos.TransactionResponse;
import com.Sowmya.bank_management_system.dto.transactionDtos.TransferRequest;
import com.Sowmya.bank_management_system.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transaction")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @RequestBody @Valid TransactionRequest request) {

        return transactionService.deposit(request);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @RequestBody @Valid TransactionRequest request) {

        return transactionService.withdraw(request);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @RequestBody @Valid TransferRequest request) {

        return transactionService.transfer(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(
            @PathVariable Long id) {

        return transactionService.findById(id);
    }

    @GetMapping("/transaction-id")
    public ResponseEntity<TransactionResponse> findByTransactionId(
            @RequestHeader String transactionId) {

        return transactionService.findByTransactionId(transactionId);
    }

    @GetMapping("/account")
    public ResponseEntity<List<TransactionResponse>> findByAccountNumber(
            @RequestHeader String accountNumber) {

        return transactionService.findByAccountNumber(accountNumber);
    }
}
