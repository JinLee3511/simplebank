package com.github.jinlee3511.simplebank.account;

import com.github.jinlee3511.simplebank.customer.Customer;
import com.github.jinlee3511.simplebank.customer.CustomerNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(AccountController.class)
public class AccountControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    private static final Long ID = 1L;
    private static final Long CUSTOMER_ID = 1L;
    private static final Currency CURRENCY = Currency.USD;
    private static final String NAME = "Alice McDonald";
    private static final String EMAIL = "alice@test.com";

    @Test
    void createAccount_returns201() throws Exception {
        // given
        Customer customer = new Customer(EMAIL, NAME);
        ReflectionTestUtils.setField(customer, "id", CUSTOMER_ID);

        Account account = new Account(customer, CURRENCY);
        ReflectionTestUtils.setField(account, "id", ID);

        when(accountService.createAccount(CUSTOMER_ID, CURRENCY)).thenReturn(account);

        // when & then
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "customerId" : 1, "currency" : "USD"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(CUSTOMER_ID))
                .andExpect(jsonPath("$.balance").value(0.00))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(header().string("Location", "/api/v1/accounts/1"));
    }

    @Test
    void createAccount_returns404_customerNotExists() throws Exception {
        // given
        when(accountService.createAccount(CUSTOMER_ID, CURRENCY))
                .thenThrow(new CustomerNotFoundException("customer not found: " + CUSTOMER_ID));

        // when & then
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "customerId" : 1, "currency" : "USD"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("customer not found: 1"));
    }

    @Test
    void createAccount_returns400_customerIdMissing() throws Exception {
        // when & then
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "currency" : "USD" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value(containsString("customerId")));

        // @Valid fails -> Spring throws before the controller runs -> service is never called
        verify(accountService, never()).createAccount(any(), any());
    }

    @Test
    void createAccount_returns400_invalidCurrency() throws Exception {
        // when & then
        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "customerId" : 1, "currency" : "EUR" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("Malformed request body"));

        // Jackson conversion error before service gets called
        verify(accountService, never()).createAccount(any(), any());
    }
}
