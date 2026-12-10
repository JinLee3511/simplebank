package com.github.jinlee3511.simplebank.customer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class CustomerServiceTest {
    @Autowired
    private CustomerService customerService;

    private static final String NAME = "Alice McDonald";
    private static final String EMAIL = "alice@test.com";

}
