package com.Sowmya.bank_management_system.controller;

import com.Sowmya.bank_management_system.dto.LoanDtos.LoanRequestDto;
import com.Sowmya.bank_management_system.dto.LoanDtos.LoanResponseDto;
import com.Sowmya.bank_management_system.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loan")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<LoanResponseDto> applyLoan(
            @RequestBody LoanRequestDto request) {

        return loanService.applyLoan(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponseDto> findById(
            @PathVariable Long id) {

        return loanService.findById(id);
    }

    @GetMapping("/number")
    public ResponseEntity<LoanResponseDto> findByLoanNumber(
            @RequestHeader String loanNumber) {

        return loanService.findByLoanNumber(loanNumber);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<LoanResponseDto>> findByCustomerId(
            @PathVariable Long customerId) {

        return loanService.findByCustomerId(customerId);
    }

    @GetMapping("/all")
    public ResponseEntity<List<LoanResponseDto>> findAll() {

        return loanService.findAll();
    }

    @PutMapping("/approve")
    public ResponseEntity<LoanResponseDto> approveLoan(
            @RequestHeader String loanNumber) {

        return loanService.approveLoan(loanNumber);
    }

    @PutMapping("/reject")
    public ResponseEntity<LoanResponseDto> rejectLoan(
            @RequestHeader String loanNumber) {

        return loanService.rejectLoan(loanNumber);
    }

    @PutMapping("/close")
    public ResponseEntity<LoanResponseDto> closeLoan(
            @RequestHeader String loanNumber) {

        return loanService.closeLoan(loanNumber);
    }
}
