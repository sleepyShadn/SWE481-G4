package com.example.movie_web.repository;

import com.example.movie_web.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    Optional<Customer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<Customer> findByFirstNameIgnoreCaseAndLastNameIgnoreCaseAndCcId(
            String firstName,
            String lastName,
            String ccId
    );
}