package com.example.movie_web.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Maps the {@code creditcards} table. Used so checkout can rely on a real {@code customers}
 * row (FK from {@code sales}) without changing unrelated application flows.
 */
@Entity
@Table(name = "creditcards")
@Getter
@Setter
@NoArgsConstructor
public class CreditCard {

    @Id
    @Column(length = 20)
    private String id;

    @Column(name = "firstname", nullable = false, length = 50)
    private String firstName;

    @Column(name = "lastname", nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false)
    private LocalDate expiration;
}
