package com.Sowmya.bank_management_system.entity;

import com.Sowmya.bank_management_system.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "BankTransaction")
@Data
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class BankTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfterTransaction;

    private String description;

    private LocalDateTime createdAt;

    // Source/account from which transaction is performed
    //from account
    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnore
    private Account account;

    // Used only for TRANSFER
    @ManyToOne
    @JoinColumn(name = "to_account_id")
    @JsonIgnore
    private Account toAccount;
}
