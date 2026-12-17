package com.Sowmya.bank_management_system.controller;

import com.Sowmya.bank_management_system.dto.LoanPaymentDtos.LoanPaymentRequest;
import com.Sowmya.bank_management_system.dto.LoanPaymentDtos.LoanPaymentResponse;
import com.Sowmya.bank_management_system.service.LoanPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loan-payment")
@RequiredArgsConstructor
public class LoanPaymentController {

    private final LoanPaymentService loanPaymentService;

    @PostMapping
    public ResponseEntity<LoanPaymentResponse> makePayment(
            @RequestBody @Valid LoanPaymentRequest request) {

        return loanPaymentService.makePayment(request);
    }

    @GetMapping
    public ResponseEntity<List<LoanPaymentResponse>> findByLoanNumber(
            @RequestHeader String loanNumber) {

        return loanPaymentService.findByLoanNumber(loanNumber);
    }
}
