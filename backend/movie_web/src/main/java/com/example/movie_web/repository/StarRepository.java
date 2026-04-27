package com.example.movie_web.repository;

import com.example.movie_web.model.Star;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StarRepository extends JpaRepository<Star, String> {


    @EntityGraph(attributePaths = {"movies", "movies.rating"})
    Optional<Star> findWithMoviesById(String id);
}