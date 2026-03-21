package com.example.movie_web.repository;

import com.example.movie_web.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovieRepository extends JpaRepository<Movie, String> {

    // ========================= BROWSE BY GENRE =========================

    @Query("""
        SELECT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE EXISTS (
            SELECT 1
            FROM m.genres g
            WHERE g.id = :genreId
        )
        ORDER BY
          CASE WHEN r.rating IS NULL THEN 1 ELSE 0 END,
          r.rating DESC,
          m.title ASC,
          m.id ASC
    """)
    Page<Movie> browseByGenreOrderByRatingDesc(@Param("genreId") Integer genreId, Pageable pageable);

    @Query("""
        SELECT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE EXISTS (
            SELECT 1
            FROM m.genres g
            WHERE g.id = :genreId
        )
        ORDER BY
          CASE WHEN r.rating IS NULL THEN 1 ELSE 0 END,
          r.rating ASC,
          m.title ASC,
          m.id ASC
    """)
    Page<Movie> browseByGenreOrderByRatingAsc(@Param("genreId") Integer genreId, Pageable pageable);

    @Query("""
        SELECT m
        FROM Movie m
        WHERE EXISTS (
            SELECT 1
            FROM m.genres g
            WHERE g.id = :genreId
        )
        ORDER BY
          m.title ASC,
          m.id ASC
    """)
    Page<Movie> browseByGenreOrderByTitleAsc(@Param("genreId") Integer genreId, Pageable pageable);

    @Query("""
        SELECT m
        FROM Movie m
        WHERE EXISTS (
            SELECT 1
            FROM m.genres g
            WHERE g.id = :genreId
        )
        ORDER BY
          m.title DESC,
          m.id ASC
    """)
    Page<Movie> browseByGenreOrderByTitleDesc(@Param("genreId") Integer genreId, Pageable pageable);

    // ========================= BROWSE BY TITLE PREFIX =========================

    @Query("""
        SELECT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE LOWER(m.title) LIKE LOWER(CONCAT(:prefix, '%'))
        ORDER BY
          CASE WHEN r.rating IS NULL THEN 1 ELSE 0 END,
          r.rating DESC,
          m.title ASC,
          m.id ASC
    """)
    Page<Movie> browseByTitlePrefixOrderByRatingDesc(@Param("prefix") String prefix, Pageable pageable);

    @Query("""
        SELECT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE LOWER(m.title) LIKE LOWER(CONCAT(:prefix, '%'))
        ORDER BY
          CASE WHEN r.rating IS NULL THEN 1 ELSE 0 END,
          r.rating ASC,
          m.title ASC,
          m.id ASC
    """)
    Page<Movie> browseByTitlePrefixOrderByRatingAsc(@Param("prefix") String prefix, Pageable pageable);

    @Query("""
        SELECT m
        FROM Movie m
        WHERE LOWER(m.title) LIKE LOWER(CONCAT(:prefix, '%'))
        ORDER BY
          m.title ASC,
          m.id ASC
    """)
    Page<Movie> browseByTitlePrefixOrderByTitleAsc(@Param("prefix") String prefix, Pageable pageable);

    @Query("""
        SELECT m
        FROM Movie m
        WHERE LOWER(m.title) LIKE LOWER(CONCAT(:prefix, '%'))
        ORDER BY
          m.title DESC,
          m.id ASC
    """)
    Page<Movie> browseByTitlePrefixOrderByTitleDesc(@Param("prefix") String prefix, Pageable pageable);
}