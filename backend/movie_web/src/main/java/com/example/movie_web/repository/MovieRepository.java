package com.example.movie_web.repository;

import com.example.movie_web.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, String> {

    // ========================= SEARCH MOVIES =========================

@Query(
    value = """
        SELECT DISTINCT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
        ORDER BY
          m.title ASC,
          m.id ASC
    """,
    countQuery = """
        SELECT COUNT(DISTINCT m)
        FROM Movie m
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
    """
)
Page<Movie> searchOrderByTitleAsc(
        @Param("title") String title,
        @Param("year") Integer year,
        @Param("director") String director,
        @Param("star") String star,
        Pageable pageable
);

@Query(
    value = """
        SELECT DISTINCT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
        ORDER BY
          m.title DESC,
          m.id ASC
    """,
    countQuery = """
        SELECT COUNT(DISTINCT m)
        FROM Movie m
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
    """
)
Page<Movie> searchOrderByTitleDesc(
        @Param("title") String title,
        @Param("year") Integer year,
        @Param("director") String director,
        @Param("star") String star,
        Pageable pageable
);

@Query(
    value = """
        SELECT DISTINCT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
        ORDER BY
          CASE WHEN r.rating IS NULL THEN 1 ELSE 0 END,
          r.rating ASC,
          m.title ASC,
          m.id ASC
    """,
    countQuery = """
        SELECT COUNT(DISTINCT m)
        FROM Movie m
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
    """
)
Page<Movie> searchOrderByRatingAsc(
        @Param("title") String title,
        @Param("year") Integer year,
        @Param("director") String director,
        @Param("star") String star,
        Pageable pageable
);

@Query(
    value = """
        SELECT DISTINCT m
        FROM Movie m
        LEFT JOIN m.rating r
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
        ORDER BY
          CASE WHEN r.rating IS NULL THEN 1 ELSE 0 END,
          r.rating DESC,
          m.title ASC,
          m.id ASC
    """,
    countQuery = """
        SELECT COUNT(DISTINCT m)
        FROM Movie m
        WHERE (:title IS NULL OR :title = '' OR LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%')))
          AND (:year IS NULL OR m.year = :year)
          AND (:director IS NULL OR :director = '' OR LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%')))
          AND (
                :star IS NULL OR :star = ''
                OR EXISTS (
                    SELECT 1
                    FROM m.stars s
                    WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))
                )
          )
    """
)
Page<Movie> searchOrderByRatingDesc(
        @Param("title") String title,
        @Param("year") Integer year,
        @Param("director") String director,
        @Param("star") String star,
        Pageable pageable
);


@Query("""
    SELECT DISTINCT m
    FROM Movie m
    LEFT JOIN FETCH m.genres
    LEFT JOIN FETCH m.stars
    LEFT JOIN FETCH m.rating
    WHERE m.id = :movieId
""")
Optional<Movie> findMovieDetailsById(@Param("movieId") String movieId);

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