package com.github.jinlee3511.simplebank.account;

import com.github.jinlee3511.simplebank.customer.Customer;
import com.github.jinlee3511.simplebank.customer.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerService customerService;

    @Transactional
    public Account createAccount(Long customerId, Currency currency) {
        Customer customer = customerService.getCustomerById(customerId);

        Account account = new Account(customer, currency);
        accountRepository.save(account);

        return account;
    }
}
