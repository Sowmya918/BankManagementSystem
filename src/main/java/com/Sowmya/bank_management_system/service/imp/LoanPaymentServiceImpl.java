package com.Sowmya.bank_management_system.service.imp;

import com.Sowmya.bank_management_system.dto.LoanPaymentDtos.LoanPaymentRequest;
import com.Sowmya.bank_management_system.dto.LoanPaymentDtos.LoanPaymentResponse;
import com.Sowmya.bank_management_system.entity.Loan;
import com.Sowmya.bank_management_system.entity.LoanPayment;
import com.Sowmya.bank_management_system.enums.LoanStatus;
import com.Sowmya.bank_management_system.exception.LoanNotFoundException;
import com.Sowmya.bank_management_system.repository.LoanPaymentRepository;
import com.Sowmya.bank_management_system.repository.LoanRepository;
import com.Sowmya.bank_management_system.service.LoanPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanPaymentServiceImpl implements LoanPaymentService {

    private final LoanPaymentRepository loanPaymentRepository;
    private final LoanRepository loanRepository;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<LoanPaymentResponse> makePayment(
            LoanPaymentRequest request) {

        if (request.getAmount() == null ||
                request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        Loan loan = loanRepository
                .findByLoanNumber(request.getLoanNumber())
                .orElseThrow(
                        () -> new LoanNotFoundException("Loan not found")
                );

        if (loan.getStatus() != LoanStatus.ACTIVE &&
                loan.getStatus() != LoanStatus.APPROVED) {

            throw new IllegalArgumentException(
                    "Payment cannot be made for this loan"
            );
        }

        if (loan.getOutstandingAmount()
                .compareTo(request.getAmount()) < 0) {

            throw new IllegalArgumentException(
                    "Payment amount cannot be greater than outstanding amount"
            );
        }

        BigDecimal newOutstandingAmount =
                loan.getOutstandingAmount()
                        .subtract(request.getAmount());

        loan.setOutstandingAmount(newOutstandingAmount);

        if (newOutstandingAmount.compareTo(BigDecimal.ZERO) == 0) {
            loan.setStatus(LoanStatus.CLOSED);
        } else {
            loan.setStatus(LoanStatus.ACTIVE);
        }

        loanRepository.save(loan);

        LoanPayment payment = new LoanPayment();

        payment.setPaymentId(generatePaymentId());
        payment.setAmount(request.getAmount());
        payment.setPaymentDate(LocalDateTime.now());
        payment.setLoan(loan);

        LoanPayment savedPayment =
                loanPaymentRepository.save(payment);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        objectMapper.convertValue(
                                savedPayment,
                                LoanPaymentResponse.class
                        )
                );
    }

    @Override
    public ResponseEntity<List<LoanPaymentResponse>> findByLoanNumber(
            String loanNumber) {

        loanRepository.findByLoanNumber(loanNumber)
                .orElseThrow(
                        () -> new LoanNotFoundException("Loan not found")
                );

        List<LoanPaymentResponse> responses = new ArrayList<>();

        for (LoanPayment payment :
                loanPaymentRepository.findByLoanLoanNumber(loanNumber)) {

            responses.add(
                    objectMapper.convertValue(
                            payment,
                            LoanPaymentResponse.class
                    )
            );
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(responses);
    }

    private String generatePaymentId() {

        return "PAY-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }
}
