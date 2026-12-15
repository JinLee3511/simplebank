package com.github.jinlee3511.simplebank.customer;



import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;


import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {
    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private static final String NAME = "Alice McDonald";
    private static final String EMAIL = "alice@test.com";
    private static final Long ID = 1L;

    @Test
    void createCustomer_throwsWhenEmailExists() {
        // given
        when(customerRepository.existsByEmail(EMAIL)).thenReturn(true);

        // when
        assertThatThrownBy(() -> customerService.createCustomer(EMAIL, NAME))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessage("email already exists");

        // then
        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void createCustomer_emailGetNormalized() {
        // given
        when(customerRepository.existsByEmail(EMAIL)).thenReturn(false);

        // when
        customerService.createCustomer(" Alice@tEST.CoM \n\t", NAME);

        // then
        verify(customerRepository).existsByEmail(EMAIL);
        verify(customerRepository).saveAndFlush(any());
    }

    @Test
    void createCustomer_concurrentDuplicate_throwsDuplicateEmail() {
        // given
        DataIntegrityViolationException e = new DataIntegrityViolationException("duplicate key: customers_email_key");
        when(customerRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(customerRepository.saveAndFlush(any())).thenThrow(e);

        // when/then
        assertThatThrownBy(() -> customerService.createCustomer(EMAIL, NAME))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessage("email already exists")
                .cause()
                .isSameAs(e);
    }

    @Test
    void getCustomerById_returnsCustomer_whenExists() {
        // given
        Customer customer = new Customer(EMAIL, NAME);
        when(customerRepository.findById(ID)).thenReturn(Optional.of(customer));

        // when
        Customer customerById = customerService.getCustomerById(ID);

        // then
        assertThat(customerById).isSameAs(customer);
    }

    @Test
    void getCustomerById_customerIdNotExist_throwsCustomerNotFoundException() {
        // given
        when(customerRepository.findById(ID)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> customerService.getCustomerById(ID))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("customer not found: " + ID);
    }

}
