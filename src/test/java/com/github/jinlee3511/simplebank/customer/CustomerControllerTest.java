package com.github.jinlee3511.simplebank.customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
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

    @Test
    void createCustomer_returns400_emailEmpty() throws Exception {
        // when & then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email" : "", "name" : "Alice McDonald"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void createCustomer_returns201() throws Exception {
        // given
        Customer customer = new Customer(EMAIL, NAME);
        ReflectionTestUtils.setField(customer, "id", ID);
        when(customerService.createCustomer(EMAIL, NAME)).thenReturn(customer);

        // when & then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email" : "alice@test.com", "name" : "Alice McDonald" }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.name").value(NAME))
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(header().string("Location", "/api/v1/customers/1"));
    }

    @Test
    void createCustomer_returns409_emailExists() throws Exception {
        // given
        when(customerService.createCustomer(EMAIL, NAME))
                .thenThrow(new DuplicateEmailException("email already exists"));

        // when & then
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email" : "alice@test.com", "name" : "Alice McDonald" }
                                """))
                .andExpect(status().isConflict()) // 409
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"))
                .andExpect(jsonPath("$.message").value("email already exists"));
    }

}
