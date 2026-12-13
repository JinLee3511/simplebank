package com.github.jinlee3511.simplebank.customer;



import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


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

    @Test
    void createCustomer_throwsWhenEmailExists() {
        // given
        when(customerRepository.existsByEmail(EMAIL)).thenReturn(true);

        // when
        assertThatThrownBy(() -> customerService.createCustomer(EMAIL, NAME))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessage("email already exists");

        // then
        verify(customerRepository, never()).save(any());
    }

    @Test
    void createCustomer_emailGetNormalized() {
        // given
        when(customerRepository.existsByEmail(EMAIL)).thenReturn(false);

        // when
        customerService.createCustomer(" Alice@tEST.CoM \n\t", NAME);

        // then
        verify(customerRepository).existsByEmail(EMAIL);
        verify(customerRepository).save(any());
    }

}
