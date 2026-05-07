package com.example.movie_web.repository;

import com.example.movie_web.model.CreditCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface CreditCardRepository extends JpaRepository<CreditCard, String> {

    Optional<CreditCard> findByIdAndFirstNameIgnoreCaseAndLastNameIgnoreCaseAndExpiration(
            String id,
            String firstName,
            String lastName,
            LocalDate expiration
    );
}