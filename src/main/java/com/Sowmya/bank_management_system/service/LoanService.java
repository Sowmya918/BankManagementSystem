package com.Sowmya.bank_management_system.service;

import com.Sowmya.bank_management_system.dto.LoanDtos.LoanRequestDto;
import com.Sowmya.bank_management_system.dto.LoanDtos.LoanResponseDto;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface LoanService {

    ResponseEntity<LoanResponseDto> applyLoan(LoanRequestDto request);

    ResponseEntity<LoanResponseDto> findById(Long id);

    ResponseEntity<LoanResponseDto> findByLoanNumber(String loanNumber);

    ResponseEntity<List<LoanResponseDto>> findByCustomerId(Long customerId);

    ResponseEntity<List<LoanResponseDto>> findAll();

    ResponseEntity<LoanResponseDto> approveLoan(String loanNumber);

    ResponseEntity<LoanResponseDto> rejectLoan(String loanNumber);

    ResponseEntity<LoanResponseDto> closeLoan(String loanNumber);
}
