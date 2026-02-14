package com.example.demo.repository;

import com.example.demo.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Integer> {

    /**
     *Search movies by title, year, director, and stars
     *sorting by title/rating
     */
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

    /**
     * Find movies by genre with proper pagination support
     */
    @Query(value = "SELECT DISTINCT m FROM Movie m " +
            "LEFT JOIN m.genres g " +
            "WHERE g.id = :genreId",
            countQuery = "SELECT COUNT(DISTINCT m.id) FROM Movie m " +
            "LEFT JOIN m.genres g " +
            "WHERE g.id = :genreId")
    Page<Movie> findByGenre(@Param("genreId") Integer genreId, Pageable pageable);

    /**
     * Find movies by title starting character
     */
    @Query(value = "SELECT DISTINCT m FROM Movie m " +
            "WHERE UPPER(SUBSTRING(m.title, 1, 1)) = UPPER(:firstChar)",
            countQuery = "SELECT COUNT(DISTINCT m.id) FROM Movie m " +
            "WHERE UPPER(SUBSTRING(m.title, 1, 1)) = UPPER(:firstChar)")
    Page<Movie> findByTitleStartsWithIgnoreCase(@Param("firstChar") String firstChar, Pageable pageable);

    /**
     * Find by ID with all related data eagerly loaded
     */
    @Query("SELECT m FROM Movie m " +
            "LEFT JOIN FETCH m.genres " +
            "LEFT JOIN FETCH m.stars " +
            "LEFT JOIN FETCH m.rating " +
            "WHERE m.id = :id")
    Optional<Movie> findByIdWithDetails(@Param("id") Integer id);
}
