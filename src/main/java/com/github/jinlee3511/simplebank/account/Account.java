package com.github.jinlee3511.simplebank.account;

import com.github.jinlee3511.simplebank.customer.Customer;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA needs it; protected blocks empty accounts from outside
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many accounts belong to one customer. The FK itself is created by Flyway (V3).
    // optional = false: an account always has a customer. A null is rejected by the DB (NOT NULL) on INSERT.
    // If the customer id doesn't exist in the DB, the foreign key rejects the INSERT (last line of defense).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)  // Optional: Assign column name
    private Customer customer;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO; // starts at zero: money only comes in through deposits

    @Enumerated(EnumType.STRING) // ORDINAL breaks old rows if the enum order changes
    @Column(nullable = false, length = 3)
    private Currency currency;

    @CreationTimestamp
    @Column(nullable = false, updatable = false) // hibernate removes this column during update query if provided
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    public Account(Customer customer, Currency currency) {
        validateCustomer(customer);
        validateCurrency(currency);

        this.customer = customer;
        this.currency = currency;
    }

    private static void validateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("customer is null");
        }
    }

    private static void validateCurrency(Currency currency) {
        if (currency == null) {
            throw new IllegalArgumentException("currency is null");
        }
    }


}
