package com.github.jinlee3511.simplebank.customer;

import com.github.jinlee3511.simplebank.exceptions.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {

    @Autowired
    MockMvc mockMvc; // performs API requests to controller

    @MockitoBean
    CustomerService customerService; // fake service

    private static final String NAME = "Alice McDonald";
    private static final String EMAIL = "alice@test.com";
    private static final Long ID = 1L;

    @Test
    void getCustomer_returns200_whenExists() throws Exception {
        // given
        Customer customer = new Customer(EMAIL, NAME);
        ReflectionTestUtils.setField(customer, "id", ID); // Test tool Spring provides
        when(customerService.getCustomerById(ID)).thenReturn(customer);

        // when & then
        mockMvc.perform(get("/api/v1/customers/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID)) // $: json, $.id: id field of json
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void getCustomer_returns404_whenMissing() throws Exception {
        // given
        when(customerService.getCustomerById(ID)).thenThrow(new CustomerNotFoundException("customer not found: " + ID));

        // when & then
        mockMvc.perform(get("/api/v1/customers/{id}", ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("customer not found: " + ID))
                .andExpect(jsonPath("$.code").value("CUSTOMER_NOT_FOUND"));
                                                            // use hardcoded value for code
                                                            // -> ENUM name might change but client cannot know
    }

}
