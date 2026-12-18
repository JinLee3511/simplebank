package com.github.jinlee3511.simplebank.account;

import com.github.jinlee3511.simplebank.customer.Customer;
import com.github.jinlee3511.simplebank.customer.CustomerNotFoundException;
import com.github.jinlee3511.simplebank.customer.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private AccountService accountService;

    private static final String EMAIL = "alice@test.com";
    private static final String NAME = "Alice McDonald";
    private static final Long ID = 1L;
    private static final Currency CURRENCY = Currency.USD;

    @Test
    void createAccount_customerNotExists_throwsCustomerNotFound() {
        // given
        when(customerService.getCustomerById(ID))
                .thenThrow(new CustomerNotFoundException("customer not found: " + ID));

        // when & then
        assertThatThrownBy(() -> accountService.createAccount(ID, CURRENCY))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessage("customer not found: " + ID);

        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccount_customerExists_returnsAccount() {
        // given
        Customer customer = new Customer(EMAIL, NAME);
        when(customerService.getCustomerById(ID)).thenReturn(customer);

        // when
        Account account = accountService.createAccount(ID, CURRENCY);

        // then
        assertThat(account.getCustomer()).isSameAs(customer);
        assertThat(account.getCurrency()).isEqualTo(CURRENCY);
        verify(accountRepository).save(any());
    }
}
