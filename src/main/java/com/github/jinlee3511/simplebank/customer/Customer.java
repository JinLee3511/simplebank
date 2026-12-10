package com.github.jinlee3511.simplebank.customer;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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

    @CreationTimestamp // hibernate auto generate timestamp when created
    @Column(nullable = false, updatable = false) // Hibernate leaves this column out of UPDATE statements (w/o error)
    private Instant createdAt; // Instant: always UTC time

    @UpdateTimestamp // hibernate auto generate timestamp when created/updated
    @Column(nullable = false)
    private Instant updatedAt;


    public Customer(String email, String name) {
        this.email = formatEmail(email);
        this.name = formatName(name); // keep original case
    }

    private static void validateEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("email is null");
        }

        if (email.isBlank()) {
            throw new IllegalArgumentException("email is blank");
        }
    }

    private static void validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("name is null");
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException("name is blank");
        }
    }

    public static String formatEmail(String email) {
        validateEmail(email);

        // Locale.ROOT: same lowercase rule on every server, regardless of its language setting
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public static String formatName(String name) {
        validateName(name);
        return name.strip();
    }
}
