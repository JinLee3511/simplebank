package com.github.jinlee3511.simplebank.customer;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest // integration test (Spring & DB)
@Transactional // rolls back after each test
public class CustomerRepositoryTest {
    @Autowired
    private CustomerRepository customerRepository;

    private static final String NAME = "Alice McDonald";
    private static final String EMAIL = "alice@test.com";

    @Test
    void save_fillsIdAndTimestamps() {
        Customer customer = new Customer(EMAIL, NAME);

        // send the SQL now (Hibernate may delay it until later)
        customerRepository.saveAndFlush(customer);

        // hibernate auto-fills the id after save
        assertThat(customer.getId()).isNotNull();
        assertThat(customer.getCreatedAt()).isNotNull();
        assertThat(customer.getUpdatedAt()).isNotNull();

    }

    @Test
    void existsByEmail_matchesExactValueOnly() {
        Customer customer = new Customer(EMAIL, NAME);
        customerRepository.saveAndFlush(customer);

        assertThat(customerRepository.existsByEmail(EMAIL)).isTrue();
        assertThat(customerRepository.existsByEmail("bob@test.com")).isFalse();
        assertThat(customerRepository.existsByEmail("Alice@test.com")).isFalse();
    }
}
