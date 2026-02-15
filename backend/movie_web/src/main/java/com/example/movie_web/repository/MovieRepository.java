package com.example.movie_web.repository;

import com.example.movie_web.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, String> { // ID is String

    @Query(value = "SELECT DISTINCT m FROM Movie m " +
            "LEFT JOIN m.stars s " +
            "WHERE (:title IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:year IS NULL OR m.year = :year) " +
            "AND (:director IS NULL OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%'))) " +
            "AND (:star IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%')))",
            countQuery = "SELECT COUNT(DISTINCT m.id) FROM Movie m " +
            "LEFT JOIN m.stars s " +
            "WHERE (:title IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:year IS NULL OR m.year = :year) " +
            "AND (:director IS NULL OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%'))) " +
            "AND (:star IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%')))")
    Page<Movie> searchMovies(
            @Param("title") String title,
            @Param("year") Integer year,
            @Param("director") String director,
            @Param("star") String star,
            Pageable pageable
    );

    @Query(value = "SELECT DISTINCT m FROM Movie m " +
            "LEFT JOIN m.genres g " +
            "WHERE g.id = :genreId")
    Page<Movie> findByGenre(@Param("genreId") Integer genreId, Pageable pageable);

    @Query(value = "SELECT m FROM Movie m " +
            "WHERE UPPER(SUBSTRING(m.title, 1, 1)) = UPPER(:firstChar)")
    Page<Movie> findByTitleStartsWithIgnoreCase(@Param("firstChar") String firstChar, Pageable pageable);

    // Matches the String ID from your SQL
    @Query("SELECT m FROM Movie m " +
            "LEFT JOIN FETCH m.genres " +
            "LEFT JOIN FETCH m.stars " +
            "WHERE m.id = :id")
    Optional<Movie> findByIdWithDetails(@Param("id") String id);
}