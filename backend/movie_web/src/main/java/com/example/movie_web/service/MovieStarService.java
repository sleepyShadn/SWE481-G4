package com.example.movie_web.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MovieStarService {

    // Return movie details by movieId
    public Optional<Map<String, Object>> getMovieById(String movieId) {
        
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
    public Optional<Map<String, Object>> getStarById(String starId) {
        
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
        return Optional.empty(); // أي نجم ثاني = 404
    }
}