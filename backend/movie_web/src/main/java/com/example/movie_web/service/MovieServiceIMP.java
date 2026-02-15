package com.example.movie_web.service;
//delete this --make it full of empty methods
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Rating;
import com.example.movie_web.model.Star;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service //performs the business logic
@Transactional(readOnly = true)
public class MovieService {
    @PersistenceContext
    private EntityManager em;

// USED IN: GET  /api/movies/search     ?title=...&year=...&director=...&star=...&sortBy=...&sortDirection=...&page=...&pageSize=...
// Case Insensitivity, Partial Matches, Sorting, Pagination
// LOGIC: Return movies that match the search criteria, sorted and paginated according to user preferences.
    public Page<Movie> searchMovies(String title, Integer year, String director, String star,
                                    String sortBy, String sortDirection, Integer page, Integer pageSize) {
        // JOIN FETCH to prevent N+1 queries
        String base = "SELECT DISTINCT m FROM Movie m LEFT JOIN FETCH m.stars s LEFT JOIN FETCH m.genres g WHERE 1=1 ";
        String countBase = "SELECT COUNT(DISTINCT m.id) FROM Movie m LEFT JOIN m.stars s WHERE 1=1 ";
        StringBuilder where = new StringBuilder();

        if (title != null && !title.isEmpty()) where.append(" AND LOWER(m.title) LIKE LOWER(CONCAT('%', :title, '%'))");
        if (year != null) where.append(" AND m.year = :year");
        if (director != null && !director.isEmpty()) where.append(" AND LOWER(m.director) LIKE LOWER(CONCAT('%', :director, '%'))");
        if (star != null && !star.isEmpty()) where.append(" AND LOWER(s.name) LIKE LOWER(CONCAT('%', :star, '%'))");

        // Sort Validation (White Listing)
        List<String> allowedSortFields = List.of("title", "year", "rating");
        String finalSortBy = allowedSortFields.contains(sortBy) ? sortBy : "title";

        String order = "";
        Sort.Direction dir = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        order = " ORDER BY m." + finalSortBy + (dir.isDescending() ? " DESC" : " ASC");

        TypedQuery<Movie> query = em.createQuery(base + where.toString() + order, Movie.class);
        TypedQuery<Long> countQuery = em.createQuery(countBase + where.toString(), Long.class);

        if (title != null && !title.isEmpty()) { query.setParameter("title", title); countQuery.setParameter("title", title); }
        if (year != null) { query.setParameter("year", year); countQuery.setParameter("year", year); }
        if (director != null && !director.isEmpty()) { query.setParameter("director", director); countQuery.setParameter("director", director); }
        if (star != null && !star.isEmpty()) { query.setParameter("star", star); countQuery.setParameter("star", star); }

        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));
        query.setFirstResult(pg * sz);
        query.setMaxResults(sz);

        List<Movie> results = query.getResultList();
        Long total = countQuery.getSingleResult();

        Pageable pageable = PageRequest.of(pg, sz, dir, finalSortBy);
        return new PageImpl<>(results, pageable, total == null ? 0 : total);
    }

// USED IN: GET  /api/movies/genres
// LOGIC: Return list of all genres (alphabetically).
    public List<Genre> getGenres() {
        TypedQuery<Genre> q = em.createQuery("SELECT g FROM Genre g ORDER BY g.name ASC", Genre.class);
        return q.getResultList();
    }

// USED IN: GET  /api/movies/by-genre/{genreId}   ?page=...&pageSize=...
// LOGIC: Return movies that belong to a specific genre, with pagination (based on user choice)
    public Page<Movie> getMoviesByGenre(Integer genreId, Integer page, Integer pageSize) {
        // FETCH and ORDER BY for stable pagination
        String base = "SELECT m FROM Movie m JOIN FETCH m.genres g2 JOIN FETCH m.stars s WHERE EXISTS (SELECT 1 FROM m.genres g WHERE g.id = :genreId) ORDER BY m.title ASC";
        String countBase = "SELECT COUNT(m) FROM Movie m JOIN m.genres g WHERE g.id = :genreId";
        
        TypedQuery<Movie> query = em.createQuery(base, Movie.class);
        TypedQuery<Long> countQuery = em.createQuery(countBase, Long.class);
        query.setParameter("genreId", genreId);
        countQuery.setParameter("genreId", genreId);

        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));
        query.setFirstResult(pg * sz);
        query.setMaxResults(sz);
        
        List<Movie> results = query.getResultList();
        Long total = countQuery.getSingleResult();
        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, total == null ? 0 : total);
    }

// USED IN:GET  /api/movies/title-characters
// LOGIC: Return list of unique (no duplicate) first characters of movie titles (alphabetically)
    public List<String> getTitleCharacters() {
        TypedQuery<String> q = em.createQuery("SELECT DISTINCT UPPER(SUBSTRING(m.title,1,1)) FROM Movie m WHERE m.title IS NOT NULL", String.class);
        List<String> chars = q.getResultList();
        if (chars == null) return Collections.emptyList();
        List<String> cleaned = new ArrayList<>();
        for (String s : chars) if (s != null && !s.isBlank()) cleaned.add(s);
        Collections.sort(cleaned);
        return cleaned;
    }

// USED IN: GET  /api/movies/by-title-char/{firstChar}   ?page=......&pageSize=...
// LOGIC: Return movies whose titles start with a specific character, with pagination (based on user choice)
    public Page<Movie> getMoviesByTitleChar(String firstChar, Integer page, Integer pageSize) {
        // IMPROVEMENT: Added FETCH and ORDER BY for stable pagination
        String base = "SELECT m FROM Movie m LEFT JOIN FETCH m.stars LEFT JOIN FETCH m.genres WHERE UPPER(SUBSTRING(m.title,1,1)) = UPPER(:firstChar) ORDER BY m.title ASC";
        String countBase = "SELECT COUNT(m) FROM Movie m WHERE UPPER(SUBSTRING(m.title,1,1)) = UPPER(:firstChar)";
        
        TypedQuery<Movie> query = em.createQuery(base, Movie.class);
        TypedQuery<Long> countQuery = em.createQuery(countBase, Long.class);
        query.setParameter("firstChar", firstChar);
        countQuery.setParameter("firstChar", firstChar);

        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));
        query.setFirstResult(pg * sz);
        query.setMaxResults(sz);
        
        List<Movie> results = query.getResultList();
        Long total = countQuery.getSingleResult();
        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, total == null ? 0 : total);
    }

// USED IN: GET  /api/movies/{id}
// LOGIC: Return detailed information about a specific movie, including its genres and stars
    public Movie getMovieById(String id) {
        TypedQuery<Movie> q = em.createQuery("SELECT m FROM Movie m LEFT JOIN FETCH m.genres LEFT JOIN FETCH m.stars WHERE m.id = :id", Movie.class);
        q.setParameter("id", id);
        List<Movie> list = q.getResultList();
        return list.isEmpty() ? null : list.get(0);
    }
}