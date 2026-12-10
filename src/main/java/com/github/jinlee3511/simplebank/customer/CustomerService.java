package com.github.jinlee3511.simplebank.customer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Transactional
    public Long createCustomer(String email, String name) {
        String normalizedEmail = Customer.formatEmail(email);

        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("email already exists");
        }

        Customer customer = new Customer(email, name);

        customerRepository.save(customer);
        return customer.getId();
    }
}
