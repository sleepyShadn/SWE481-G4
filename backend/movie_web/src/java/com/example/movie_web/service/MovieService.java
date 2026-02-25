package com.example.movie_web.service;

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
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

// static mock data for now
// will implement actual database queries after phase3

@Service //performs the business logic
@Transactional(readOnly = true)
public class MovieService {

    //@PersistenceContext
    //private EntityManager em; --will be used in the future when we implement actual database queries using JPQL or Criteria API. For now, we will return static mock data to test the API endpoints and frontend integration.

// USED IN: GET  /api/movies/search      ?title=...&year=...&director=...&star=...&sortBy=...&sortDirection=...&page=...&pageSize=...
// Case Insensitivity, Partial Matches, Sorting, Pagination
// LOGIC: Return movies that match the search criteria, sorted and paginated according to user preferences.
    public Page<Movie> searchMovies(String title, Integer year, String director, String star,
                                    String sortBy, String sortDirection, Integer page, Integer pageSize) {

        // Static Mock Data
        Movie m1 = new Movie();
        m1.setId("tt0111161");
        m1.setTitle("Mock: The Shawshank Redemption");
        m1.setYear(1994);
        m1.setDirector("Frank Darabont");

        Genre g1 = new Genre();
        g1.setId(2);
        g1.setName("Drama (Mock)");

        Star s1 = new Star();
        s1.setId("nm0000209");
        s1.setName("Tim Robbins (Mock)");

        // If your Movie model uses different field names, adjust these setters
        m1.setGenres(List.of(g1));
        m1.setStars(List.of(s1));

        Rating r = new Rating();
        r.setMovieId(m1.getId());
        r.setMovie(m1);
        r.setRating(9.3f);
        r.setNumVotes(1000);

        m1.setRating(r);

        List<Movie> results = List.of(m1);

        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));

        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, 1);
    }

// USED IN: GET  /api/movies/genres
// LOGIC: Return list of all genres (alphabetically).
    public List<Genre> getGenres() {
        Genre g1 = new Genre();
        g1.setId(1);
        g1.setName("Action (Mock)");

        Genre g2 = new Genre();
        g2.setId(2);
        g2.setName("Drama (Mock)");

        return List.of(g1, g2);
    }

// USED IN: GET  /api/movies/by-genre/{genreId}   ?page=...&pageSize=...
// LOGIC: Return movies that belong to a specific genre, with pagination (based on user choice)
    public Page<Movie> getMoviesByGenre(Integer genreId, Integer page, Integer pageSize) {
        Movie m1 = new Movie();
        m1.setId("tt0137523");
        m1.setTitle("Mock Genre Result: Fight Club");
        m1.setYear(1999);
        m1.setDirector("David Fincher");

        Genre g = new Genre();
        g.setId(genreId != null ? genreId : 1);
        g.setName("Action (Mock)");

        Star s = new Star();
        s.setId("nm0000093");
        s.setName("Brad Pitt (Mock)");

        m1.setGenres(List.of(g));
        m1.setStars(List.of(s));

        Rating r = new Rating();
        r.setMovieId(m1.getId());
        r.setMovie(m1);
        r.setRating(8.8f);
        r.setNumVotes(500);

        m1.setRating(r);

        List<Movie> results = List.of(m1);
        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));

        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, 1);
    }

// USED IN:GET  /api/movies/title-characters
// LOGIC: Return list of unique (no duplicate) first characters of movie titles (alphabetically)
    public List<String> getTitleCharacters() {
        return List.of("0", "1", "A", "B", "C", "D");
    }

// USED IN: GET  /api/movies/by-title-char/{firstChar}   ?page=......&pageSize=...
// LOGIC: Return movies whose titles start with a specific character, with pagination (based on user choice)
    public Page<Movie> getMoviesByTitleChar(String firstChar, Integer page, Integer pageSize) {
        Movie m1 = new Movie();
        m1.setId("tt0068646");
        m1.setTitle(firstChar + ": Mock Character Movie");
        m1.setYear(1972);
        m1.setDirector("Mock Director");

        Genre g = new Genre();
        g.setId(2);
        g.setName("Drama (Mock)");

        Star s = new Star();
        s.setId("nm0000199");
        s.setName("Al Pacino (Mock)");

        m1.setGenres(List.of(g));
        m1.setStars(List.of(s));

        Rating r = new Rating();
        r.setMovieId(m1.getId());
        r.setMovie(m1);
        r.setRating(9.2f);
        r.setNumVotes(800);

        m1.setRating(r);

        List<Movie> results = List.of(m1);
        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));

        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, 1);
    }
    public static Optional<Map<String, Object>> getMovieById(String movieId) {
        
        Map<String, Object> movie = new HashMap<>();
        
        // فيلم Shawshank Redemption
        if (movieId.equals("tt0111161")) {
            movie.put("id", "tt0111161");
            movie.put("title", "The Shawshank Redemption");
            movie.put("year", 1994);
            movie.put("director", "Frank Darabont");
            movie.put("genres", List.of("Drama"));
            movie.put("rating", 9.3);
            movie.put("stars", List.of(
                    Map.of("id", "nm0000209", "name", "Tim Robbins"),
                    Map.of("id", "nm0000151", "name", "Morgan Freeman")
            ));
            return Optional.of(movie);
        }
        
        // فيلم Forrest Gump
        if (movieId.equals("tt0109830")) {
            movie.put("id", "tt0109830");
            movie.put("title", "Forrest Gump");
            movie.put("year", 1994);
            movie.put("director", "Robert Zemeckis");
            movie.put("genres", List.of("Drama", "Romance"));
            movie.put("rating", 8.8);
            movie.put("stars", List.of(
                    Map.of("id", "nm0000151", "name", "Morgan Freeman"),
                    Map.of("id", "nm0000706", "name", "Robin Wright")
            ));
            return Optional.of(movie);
        }
        
        return Optional.empty(); // أي فيلم ثاني = 404
    }

    // Return star details by starId
    public static Optional<Map<String, Object>> getStarById(String starId) {
        
        Map<String, Object> star = new HashMap<>();
        
        // Morgan Freeman
        if (starId.equals("nm0000151")) {
            star.put("id", "nm0000151");
            star.put("name", "Morgan Freeman");
            star.put("birthYear", 1937);
            star.put("movies", List.of(
                    Map.of("id", "tt0111161", "title", "The Shawshank Redemption", "year", 1994),
                    Map.of("id", "tt0109830", "title", "Forrest Gump", "year", 1994)
            ));
            return Optional.of(star);
        }
        
        // Tim Robbins
        if (starId.equals("nm0000209")) {
            star.put("id", "nm0000209");
            star.put("name", "Tim Robbins");
            star.put("birthYear", 1958);
            star.put("movies", List.of(
                    Map.of("id", "tt0111161", "title", "The Shawshank Redemption", "year", 1994)
            ));
            return Optional.of(star);
        }
        // Robin Wright
       if (starId.equals("nm0000706")) {
           star.put("id", "nm0000706");
           star.put("name", "Robin Wright");
           star.put("birthYear", 1966);
           star.put("movies", List.of(
                    Map.of("id", "tt0109830", "title", "Forrest Gump", "year", 1994)
    ));
    return Optional.of(star);
}
        return Optional.empty();
    }

}