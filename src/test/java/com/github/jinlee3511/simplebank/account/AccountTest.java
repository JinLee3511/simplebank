package com.github.jinlee3511.simplebank.account;

import com.github.jinlee3511.simplebank.customer.Customer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

public class AccountTest {

    private static final String EMAIL = "alice@test.com";
    private static final String NAME = "Alice McDonald";
    private static final Customer CUSTOMER = new Customer(EMAIL, NAME);

    private static final Currency CURRENCY = Currency.USD;

    @Nested
    @DisplayName("constructor")
    class Create {

        @Test
        void createSuccess_balanceZero() {
            Account account = new Account(CUSTOMER, CURRENCY);

            assertThat(account.getCustomer()).isSameAs(CUSTOMER);
            assertThat(account.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(account.getCurrency()).isEqualTo(CURRENCY);
        }

        @Test
        void createFail_customerIsNull() {
            assertThatThrownBy(() -> new Account(null, CURRENCY))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("customer is null");
        }

        @Test
        void createFail_currencyIsNull() {
            assertThatThrownBy(() -> new Account(CUSTOMER, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("currency is null");
        }
    }
}
