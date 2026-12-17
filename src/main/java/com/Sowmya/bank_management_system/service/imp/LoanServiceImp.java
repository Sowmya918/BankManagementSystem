package com.Sowmya.bank_management_system.service.imp;

import com.Sowmya.bank_management_system.dto.LoanDtos.LoanRequestDto;
import com.Sowmya.bank_management_system.dto.LoanDtos.LoanResponseDto;
import com.Sowmya.bank_management_system.entity.Customer;
import com.Sowmya.bank_management_system.entity.Loan;
import com.Sowmya.bank_management_system.enums.LoanStatus;
import com.Sowmya.bank_management_system.exception.CustomerNotFoundException;
import com.Sowmya.bank_management_system.exception.LoanNotFoundException;
import com.Sowmya.bank_management_system.repository.CustomerRepository;
import com.Sowmya.bank_management_system.repository.LoanRepository;
import com.Sowmya.bank_management_system.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanServiceImp implements LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<LoanResponseDto> applyLoan(LoanRequestDto request) {

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(
                        () -> new CustomerNotFoundException("Customer not found")
                );

        Loan loan = new Loan();

        loan.setLoanNumber(generateLoanNumber());
        loan.setLoanType(request.getLoanType());
        loan.setAmount(request.getAmount());
        loan.setInterestRate(request.getInterestRate());
        loan.setTenure(request.getTenure());
        loan.setOutstandingAmount(request.getAmount());
        loan.setStatus(LoanStatus.PENDING);
        loan.setAppliedAt(LocalDateTime.now());
        loan.setCustomer(customer);

        Loan savedLoan = loanRepository.save(loan);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        objectMapper.convertValue(
                                savedLoan,
                                LoanResponseDto.class
                        )
                );
    }

    @Override
    public ResponseEntity<LoanResponseDto> findById(Long id) {

        Loan loan = loanRepository.findById(id)
                .orElseThrow(
                        () -> new LoanNotFoundException("Loan not found")
                );

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(
                        objectMapper.convertValue(
                                loan,
                                LoanResponseDto.class
                        )
                );
    }

    @Override
    public ResponseEntity<LoanResponseDto> findByLoanNumber(
            String loanNumber) {

        Loan loan = loanRepository.findByLoanNumber(loanNumber)
                .orElseThrow(
                        () -> new LoanNotFoundException("Loan not found")
                );

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(
                        objectMapper.convertValue(
                                loan,
                                LoanResponseDto.class
                        )
                );
    }

    @Override
    public ResponseEntity<List<LoanResponseDto>> findByCustomerId(
            Long customerId) {

        customerRepository.findById(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException(
                                "Customer not found"
                        )
                );

        List<LoanResponseDto> loanResponses = new ArrayList<>();

        for (Loan loan : loanRepository.findByCustomerId(customerId)) {

            loanResponses.add(
                    objectMapper.convertValue(
                            loan,
                            LoanResponseDto.class
                    )
            );
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(loanResponses);
    }

    @Override
    public ResponseEntity<List<LoanResponseDto>> findAll() {

        List<LoanResponseDto> loanResponses = new ArrayList<>();

        for (Loan loan : loanRepository.findAll()) {

            loanResponses.add(
                    objectMapper.convertValue(
                            loan,
                            LoanResponseDto.class
                    )
            );
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(loanResponses);
    }

    @Override
    public ResponseEntity<LoanResponseDto> approveLoan(
            String loanNumber) {

        Loan loan = loanRepository.findByLoanNumber(loanNumber)
                .orElseThrow(
                        () -> new LoanNotFoundException("Loan not found")
                );

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedAt(LocalDateTime.now());

        Loan savedLoan = loanRepository.save(loan);

        return ResponseEntity.ok(
                objectMapper.convertValue(
                        savedLoan,
                        LoanResponseDto.class
                )
        );
    }

    @Override
    public ResponseEntity<LoanResponseDto> rejectLoan(
            String loanNumber) {

        Loan loan = loanRepository.findByLoanNumber(loanNumber)
                .orElseThrow(
                        () -> new LoanNotFoundException("Loan not found")
                );

        loan.setStatus(LoanStatus.REJECTED);

        Loan savedLoan = loanRepository.save(loan);

        return ResponseEntity.ok(
                objectMapper.convertValue(
                        savedLoan,
                        LoanResponseDto.class
                )
        );
    }

    @Override
    public ResponseEntity<LoanResponseDto> closeLoan(
            String loanNumber) {

        Loan loan = loanRepository.findByLoanNumber(loanNumber)
                .orElseThrow(
                        () -> new LoanNotFoundException("Loan not found")
                );

        loan.setStatus(LoanStatus.CLOSED);

        Loan savedLoan = loanRepository.save(loan);

        return ResponseEntity.ok(
                objectMapper.convertValue(
                        savedLoan,
                        LoanResponseDto.class
                )
        );
    }

    private String generateLoanNumber() {

        return "LN-" + System.currentTimeMillis();
    }
}
