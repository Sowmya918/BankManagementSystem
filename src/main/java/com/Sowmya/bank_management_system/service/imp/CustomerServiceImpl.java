package com.Sowmya.bank_management_system.service.imp;


import com.Sowmya.bank_management_system.dto.customerDtos.CustomerRequest;
import com.Sowmya.bank_management_system.dto.customerDtos.CustomerResponse;
import com.Sowmya.bank_management_system.entity.Customer;
import com.Sowmya.bank_management_system.entity.User;
import com.Sowmya.bank_management_system.exception.CustomerNotFoundException;
import com.Sowmya.bank_management_system.exception.UserNotfound;
import com.Sowmya.bank_management_system.repository.CustomerRepository;
import com.Sowmya.bank_management_system.repository.UserRepository;
import com.Sowmya.bank_management_system.service.CustomerService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper;

    @Override
    public ResponseEntity<CustomerResponse> createCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
          User  user=userRepository.findByUsername(request.getUsername()).orElseThrow(
                  () -> new UserNotfound("Invalid username")
          );
        Customer customer =objectMapper.convertValue(request,Customer.class);
        customer.setUser(user);
        Customer dbcustomer =customerRepository.save(customer);

        user.setCustomer(dbcustomer);
        userRepository.save(user);
        CustomerResponse customerResponse =objectMapper.convertValue(dbcustomer,CustomerResponse.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(customerResponse);
    }

    @Override
    public ResponseEntity<CustomerResponse> getCustomer(Long id) {
        return ResponseEntity.status(HttpStatus.FOUND).
                body(
                        objectMapper.convertValue(
                                customerRepository.findById(id).orElseThrow(
                                        ()-> new CustomerNotFoundException("Customer not found with id " + id)
                                )
                                ,CustomerResponse.class));

    }

    @Override
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
       List<CustomerResponse> customerResponses=new ArrayList<>();
        for (Customer customer : customerRepository.findAll()) {
            customerResponses.add(objectMapper.convertValue(customer,CustomerResponse.class));
        }
        return ResponseEntity.status(HttpStatus.FOUND).body(customerResponses);
    }

    @Override
    public ResponseEntity<CustomerResponse> updateCustomer(Long id, CustomerRequest request) {
         customerRepository.findById(id).orElseThrow(
                 () -> new CustomerNotFoundException("Customer not found")
         );

        Customer customer =customerRepository.save(objectMapper.convertValue(request,Customer.class));
        return ResponseEntity.ok(objectMapper.convertValue(customer,CustomerResponse.class));
    }

    @Override
    @Transactional
    public ResponseEntity<CustomerResponse> deleteCustomer(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(
                        () -> new CustomerNotFoundException(
                                "Customer not found"
                        )
                );

        CustomerResponse customerResponse =
                objectMapper.convertValue(
                        customer,
                        CustomerResponse.class
                );

        User user = customer.getUser();

        if (user != null) {
            user.setCustomer(null);
            userRepository.save(user);
        }

        customerRepository.delete(customer);

        return ResponseEntity.ok(customerResponse);
    }

    @Override
    public ResponseEntity<CustomerResponse> getByEmail(String email) {

       Customer customer= customerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new CustomerNotFoundException("Customer not found"));

       return ResponseEntity.status(HttpStatus.FOUND).body( objectMapper.convertValue(customer,CustomerResponse.class));
    }
}
