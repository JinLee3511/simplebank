package com.github.jinlee3511.simplebank.customer;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Locale;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB creates the ID automatically (AUTO_INCREMENT)
    private Long id;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Instant createdAt; // Instant: always UTC time

    @Column(nullable = false)
    private Instant updatedAt;


    public Customer(String email, String name) {
        validateEmail(email);
        validateName(name);

        // Locale.ROOT: same lowercase rule on every server, regardless of its language setting
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.name = name.strip(); // keep original case
    }

    private void validateEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("email is null");
        }

        if (email.isBlank()) {
            throw new IllegalArgumentException("email is blank");
        }
    }

    private void validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("name is null");
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException("name is blank");
        }
    }


}
