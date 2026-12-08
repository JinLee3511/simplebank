package com.github.jinlee3511.simplebank.customer;



import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

public class CustomerTest {

    private static final String NAME = "Alice McDonald";
    private static final String EMAIL = "alice@test.com";

    @Nested
    @DisplayName("constructor")
    class Create {


        @ParameterizedTest(name = "name = [{0}]") // shown for each case
        @ValueSource(strings = {"Alice McDonald", " Alice McDonald ", "\tAlice McDonald\n"})
        @DisplayName("success: trims spaces and keeps the original case")
        void createSuccess_validNameFormat(String name) {
            Customer customer = new Customer(EMAIL, name);

            assertThat(customer.getName()).isEqualTo(NAME);
        }

        @ParameterizedTest(name = "name = [{0}]")
        @ValueSource(strings = {"    ", "\t \n\t  \n"})
        @NullAndEmptySource
        @DisplayName("fail: name - null and empty spaces")
        void createFail_emptyNamesFormat(String name) {
            assertThatThrownBy(() -> new Customer(EMAIL, name))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("name");
        }

        @ParameterizedTest(name = "email = [{0}]")
        @ValueSource(strings = {"alice@test.com", "\talice@test.com  \n", "AliCe@tEst.coM\n"})
        @DisplayName("success: trims spaces and converts to lower cases")
        void createSuccess_validEmailFormat(String email) {
            Customer customer = new Customer(email, NAME);

            assertThat(customer.getEmail()).isEqualTo(EMAIL);
        }

        @ParameterizedTest(name = "email = [{0}]")
        @ValueSource(strings = {"    ", "\t \n\t  \n"})
        @NullAndEmptySource
        @DisplayName("fail: email - null and empty spaces")
        void createFail_emptyEmailsFormat(String email) {
            assertThatThrownBy(() -> new Customer(email, NAME))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("email");
        }

    }
}
