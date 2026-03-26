package com.example.movie_web.repository;

import com.example.movie_web.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

    List<Genre> findAllByOrderByNameAsc();
}