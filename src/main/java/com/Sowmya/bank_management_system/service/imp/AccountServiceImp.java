package com.Sowmya.bank_management_system.service.imp;

import com.Sowmya.bank_management_system.dto.accountDtos.AccountRequestDto;
import com.Sowmya.bank_management_system.dto.accountDtos.AccountResponseDto;
import com.Sowmya.bank_management_system.entity.Account;
import com.Sowmya.bank_management_system.entity.Customer;
import com.Sowmya.bank_management_system.enums.AccountStatus;
import com.Sowmya.bank_management_system.exception.AccountNumberDoesNotExists;
import com.Sowmya.bank_management_system.exception.CustomerNotFoundException;
import com.Sowmya.bank_management_system.repository.AccountRepository;
import com.Sowmya.bank_management_system.repository.CustomerRepository;
import com.Sowmya.bank_management_system.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImp implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<AccountResponseDto> createAccount(AccountRequestDto requestDto) {

        Customer customer = customerRepository.findById(requestDto.getCustomerId())
                .orElseThrow(
                        () -> new CustomerNotFoundException("Customer Not Found")
                );

        Account account = new Account();

        account.setCustomer(customer);
        account.setBalance(BigDecimal.ZERO);
        account.setAccountType(requestDto.getAccountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setAccountNumber(generateAccountNumber());

        Account dbAccountObj = accountRepository.save(account);

        customer.getAccounts().add(dbAccountObj);
        customerRepository.save(customer);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        objectMapper.convertValue(
                                dbAccountObj,
                                AccountResponseDto.class
                        )
                );
    }

    @Override
    public ResponseEntity<AccountResponseDto> findById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(
                        () -> new RuntimeException("Account Not Found")
                );

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(
                        objectMapper.convertValue(
                                account,
                                AccountResponseDto.class
                        )
                );
    }

    @Override
    public ResponseEntity<AccountResponseDto> findByAccountNumber(
            String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(
                        () -> new AccountNumberDoesNotExists("Account Not Found")
                );

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(
                        objectMapper.convertValue(
                                account,
                                AccountResponseDto.class
                        )
                );
    }

    @Override
    public ResponseEntity<List<AccountResponseDto>> findByCustomerId(
            Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException(
                                "Customer with given customer id does not exist"
                        )
                );

        List<AccountResponseDto> accountResponseDtos = new ArrayList<>();

        for (Account account : customer.getAccounts()) {

            accountResponseDtos.add(
                    objectMapper.convertValue(
                            account,
                            AccountResponseDto.class
                    )
            );
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(accountResponseDtos);
    }

    @Override
    public List<AccountResponseDto> findAll() {

        List<AccountResponseDto> accountResponseDtos = new ArrayList<>();

        for (Account account : accountRepository.findAll()) {

            accountResponseDtos.add(
                    objectMapper.convertValue(
                            account,
                            AccountResponseDto.class
                    )
            );
        }

        return accountResponseDtos;
    }

    @Override
    public ResponseEntity<AccountResponseDto> updateStatus(
            String accountNumber,
            AccountStatus status) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(
                        () -> new AccountNumberDoesNotExists("Account Not Found")
                );

        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new RuntimeException("Account is already closed");
        }
        //work in progress
        account.setStatus(status);

        Account dbAccount = accountRepository.save(account);

        return ResponseEntity.ok(
                objectMapper.convertValue(
                        dbAccount,
                        AccountResponseDto.class
                )
        );
    }

    // Soft delete
    @Override
    public AccountResponseDto closeAccount(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(
                        () -> new AccountNumberDoesNotExists("Account Not Found")
                );

        account.setStatus(AccountStatus.CLOSED);

        Account dbAccount = accountRepository.save(account);

        return objectMapper.convertValue(
                dbAccount,
                AccountResponseDto.class
        );
    }

    public String generateAccountNumber() {

        return String.valueOf(System.currentTimeMillis());
    }
}
