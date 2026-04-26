package com.example.movie_web.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Maps the {@code sales} table. Checkout inserts one row per purchased unit; {@code id} is
 * database-generated (IDENTITY).
 */
@Entity
@Table(name = "sales")
@Getter
@Setter
@NoArgsConstructor
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "customerid", nullable = false)
    private Integer customerId;

    @Column(name = "movieid", nullable = false, length = 10)
    private String movieId;

    @Column(name = "saledate", nullable = false)
    private LocalDate saleDate;
}
