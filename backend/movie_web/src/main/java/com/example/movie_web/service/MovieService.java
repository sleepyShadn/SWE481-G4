package com.example.movie_web.service;

import org.springframework.stereotype.Service;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Star;
import com.example.movie_web.dto.GenreDto;
import com.example.movie_web.dto.MovieBrowseDto;
import com.example.movie_web.dto.StarDto;
import com.example.movie_web.repository.GenreRepository;
import com.example.movie_web.repository.MovieRepository;
import org.springframework.data.domain.*;
import org.springframework.transaction.annotation.Transactional;
import com.example.movie_web.dto.MovieSummaryDto;
import com.example.movie_web.dto.StarDtoDetail;
import com.example.movie_web.repository.StarRepository;
import org.springframework.cache.annotation.Cacheable;
import java.util.*;
/**
 * MovieService.
 *
 * Purpose:
 * - Provide business logic for movie browsing features.
 * - Support browsing by genre and browsing by title first character.
 * - Convert database entities into DTOs that are safe and convenient for the frontend.
 *
 * Data Source (Current):
 * - PostgreSQL "moviedb" through Spring Data JPA repositories.
 * - GenreRepository is used to retrieve genres.
 * - MovieRepository is used to retrieve movie pages for browse operations.
 *
 * JPA Flow:
 * - Controller receives the HTTP request.
 * - Controller calls this service.
 * - This service prepares paging/sorting rules and delegates database access to repositories.
 * - Repositories use JPA / Hibernate to execute the query against PostgreSQL.
 * - Returned entities are mapped here into DTOs before sending data back to the controller.
 *
 * API Mapping (via MovieController):
 * - GET /api/v1/movies/genres
 *      -> fetchAllGenresForBrowsing()
 *
 * - GET /api/v1/movies/by-genre/{genreId}?sortBy=...&sortDirection=...&page=...&pageSize=...
 *      -> fetchBrowsePageByGenre(...)
 *
 * - GET /api/v1/movies/by-title-char/{firstChar}?sortBy=...&sortDirection=...&page=...&pageSize=...
 *      -> fetchBrowsePageByTitleCharacter(...)
 *
 * Response Style:
 * - Genre endpoint returns List<GenreDto>.
 * - Browse endpoints return Page<MovieBrowseDto>.
 * - The controller can convert Page<MovieBrowseDto> into a JSON payload like:
 *   {
 *     "content": [...],
 *     "pageNumber": 0,
 *     "pageSize": 10,
 *     "totalElements": 450,
 *     "totalPages": 45
 *   }
 *
 */

@Service
@Transactional(readOnly = true)

public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final StarRepository starRepository;

     public MovieService(MovieRepository movieRepository, GenreRepository genreRepository, StarRepository starRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.starRepository = starRepository;
    }


    /**
     * Search movies with optional filters and pagination.
     *
     * Controller API:
     *  GET /api/v1/movies/search?title=...&year=...&director=...&star=...&sortBy=...&sortDirection=...&page=...&pageSize=...
     *
     * Behavior (Mock):
     * - Ignores filters for now.
     * - Returns 1 mock movie with:
     *   id=tt0111161, title="Mock: The Shawshank Redemption"
     *
     * Return:
     * - Page<Movie> (controller converts it into JSON with paging fields)
     */

    @Cacheable(
        value = "movieSearch",
        key = "{#title, #year, #director, #star, #sortBy, #sortDirection, #page, #pageSize}"
)
   public Page<MovieBrowseDto> searchMovies(
        String title,
        Integer year,
        String director,
        String star,
        String sortBy,
        String sortDirection,
        Integer page,
        Integer pageSize
) {
    String normalizedTitle = normalizeText(title);
    String normalizedDirector = normalizeText(director);
    String normalizedStar = normalizeText(star);

    int pg = Math.max(0, page == null ? 0 : page);
    int sz = Math.max(1, pageSize == null ? 10 : pageSize);

    Pageable pageRequest = PageRequest.of(pg, sz);

    Page<Movie> result;

    if ("rating".equalsIgnoreCase(sortBy)) {
        result = "desc".equalsIgnoreCase(sortDirection)
                ? movieRepository.searchOrderByRatingDesc(
                        normalizedTitle,
                        year,
                        normalizedDirector,
                        normalizedStar,
                        pageRequest
                  )
                : movieRepository.searchOrderByRatingAsc(
                        normalizedTitle,
                        year,
                        normalizedDirector,
                        normalizedStar,
                        pageRequest
                  );
    } else {
        result = "desc".equalsIgnoreCase(sortDirection)
                ? movieRepository.searchOrderByTitleDesc(
                        normalizedTitle,
                        year,
                        normalizedDirector,
                        normalizedStar,
                        pageRequest
                  )
                : movieRepository.searchOrderByTitleAsc(
                        normalizedTitle,
                        year,
                        normalizedDirector,
                        normalizedStar,
                        pageRequest
                  );
    }

    return result.map(this::toMovieBrowseDto);
}


/**
 * Return all genres for the browsing page.
 *
 * Controller API:
 *  GET /api/v1/movies/genres
 *
 * Behavior:
 * - Retrieves all genre entities from the database in ascending name order.
 * - Converts each Genre entity into a GenreDto.
 *
 * Return:
 * - List<GenreDto>
 *
 * HTTP status behavior (via controller / global exception handler):
 * - 200 OK:
 *   returned when genres are loaded successfully.
 * - 500 Internal Server Error:
 *   returned for unexpected repository / database / server-side failures.
 */
    public List<GenreDto> getGenres() {
        return genreRepository.findAllByOrderByNameAsc()
                .stream()
                .map(g -> new GenreDto(g.getId(), g.getName()))
                .toList();
    }


/** Return one paged browse result for a selected genre.
 *
 * Controller API:
 *  GET /api/v1/movies/by-genre/{genreId}?sortBy=...&sortDirection=...&page=...&pageSize=...
 *
 * Parameters:
 * - genreId: selected genre id from the path variable.
 * - sortBy: requested sort field (supported here: title, rating).
 * - sortDirection: asc or desc.
 * - page: zero-based page index.
 * - pageSize: number of items per page.
 *
 * Behavior:
 * - Builds page information using PageRequest.of(...).
 * - Chooses the appropriate MovieRepository method based on:
 *   (1) sortBy -> title or rating
 *   (2) sortDirection -> asc or desc
 * - Delegates filtering and ordering to the repository layer.
 * - Maps the returned Page<Movie> into Page<MovieBrowseDto>.
 *
 * Return:
 * - Page<MovieBrowseDto>
 *
 * HTTP status behavior (via controller / global exception handler):
 * - 200 OK:
 *   returned when the request succeeds, even if the page content is empty.
 * - 500 Internal Server Error:
 *   returned for unexpected repository / database / server-side failures.
 *
 * Notes:
 * - Unlike the earlier implementation, sorting is no longer built here through buildPageable(...).
 * - The repository now owns the actual ordering logic for:
 *   title asc / desc and rating asc / desc.
 */
@Cacheable(
        value = "moviesByGenre",
        key = "{#genreId, #sortBy, #sortDirection, #page, #pageSize}"
)
public Page<MovieBrowseDto> getMoviesByGenre(
        Integer genreId,
        String sortBy,
        String sortDirection,
        Integer page,
        Integer pageSize
) {
    int pg = Math.max(0, page == null ? 0 : page);
    int sz = Math.max(1, pageSize == null ? 10 : pageSize);

    Pageable pageable = PageRequest.of(pg, sz);
    Page<Movie> result;

    if ("rating".equalsIgnoreCase(sortBy)) {
        if ("desc".equalsIgnoreCase(sortDirection)) {
            result = movieRepository.browseByGenreOrderByRatingDesc(genreId, pageable);
        } else {
            result = movieRepository.browseByGenreOrderByRatingAsc(genreId, pageable);
        }
    } else {
        if ("desc".equalsIgnoreCase(sortDirection)) {
            result = movieRepository.browseByGenreOrderByTitleDesc(genreId, pageable);
        } else {
            result = movieRepository.browseByGenreOrderByTitleAsc(genreId, pageable);
        }
    }

    return result.map(this::toMovieBrowseDto);
}

/**
 * Return one paged browse result for movies whose titles start with a given character.
 *
 * Controller API:
 *  GET /api/v1/movies/by-title-char/{firstChar}?sortBy=...&sortDirection=...&page=...&pageSize=...
 *
 * Parameters:
 * - firstChar: the selected starting character (A-Z or 0-9).
 * - sortBy: requested sort field (supported here: title, rating).
 * - sortDirection: asc or desc.
 * - page: zero-based page index.
 * - pageSize: number of items per page.
 *
 * Behavior:
 * - Normalizes the incoming title character to ensure only one character is used.
 * - Builds page information using PageRequest.of(...).
 * - Chooses the appropriate MovieRepository method based on:
 *   (1) sortBy  -> title or rating
 *   (2) sortDirection -> asc or desc
 * - Delegates filtering and ordering to the repository layer.
 * - Maps the returned Page<Movie> into Page<MovieBrowseDto>.
 *
 * Return:
 * - Page<MovieBrowseDto>
 *
 * HTTP status behavior (via controller / global exception handler):
 * - 200 OK:
 *   returned when the request succeeds, even if the page content is empty.
 * - 400 Bad Request:
 *   returned if the provided firstChar is null or blank and normalizeFirstChar(...)
 *   throws IllegalArgumentException.
 * - 500 Internal Server Error:
 *   returned for unexpected repository / database / server-side failures.
 */
@Cacheable(
        value = "moviesByTitleChar",
        key = "{#firstChar, #sortBy, #sortDirection, #page, #pageSize}"
)
  public Page<MovieBrowseDto> getMoviesByTitleChar(
        String firstChar,
        String sortBy,
        String sortDirection,
        Integer page,
        Integer pageSize
) {
    int pg = Math.max(0, page == null ? 0 : page);
    int sz = Math.max(1, pageSize == null ? 10 : pageSize);

    String prefix = normalizeFirstChar(firstChar);
    Pageable pageable = PageRequest.of(pg, sz);
    Page<Movie> result;

    if ("rating".equalsIgnoreCase(sortBy)) {
        if ("desc".equalsIgnoreCase(sortDirection)) {
            result = movieRepository.browseByTitlePrefixOrderByRatingDesc(prefix, pageable);
        } else {
            result = movieRepository.browseByTitlePrefixOrderByRatingAsc(prefix, pageable);
        }
    } else {
        if ("desc".equalsIgnoreCase(sortDirection)) {
            result = movieRepository.browseByTitlePrefixOrderByTitleDesc(prefix, pageable);
        } else {
            result = movieRepository.browseByTitlePrefixOrderByTitleAsc(prefix, pageable);
        }
    }

    return result.map(this::toMovieBrowseDto);
}
    /**
     * Return movie details by ID (static mock dataset).
     *
     * Controller API:
     *  GET /api/v1/movies/movies/{movieId}
     *
     * Behavior (Mock):
     * - Returns hardcoded map for known IDs.
     * - Returns Optional.empty() for unknown IDs.
     *
     * Return format:
     * - { id, title, year, director, genres, rating, stars }
     */
   public Optional<MovieBrowseDto> getMovieById(String movieId) {
    if (movieId == null || movieId.isBlank()) {
        return Optional.empty();
    }

    return movieRepository.findById(movieId.trim())
            .map(this::toMovieBrowseDto);
}
    /**
     * Return star details by ID (static mock dataset).
     *
     * Controller API:
     *  GET /api/v1/movies/stars/{starId}
     *
     * Behavior (Mock):
     * - Returns hardcoded map for known IDs.
     * - Returns Optional.empty() for unknown IDs.
     *
     * Return format:
     * - { id, name, birthYear, movies: [ {id,title,year}, ... ] }
     */
    public Optional<StarDtoDetail> getStarById(String starId) {
    if (starId == null || starId.isBlank()) {
        return Optional.empty();
    }

    return starRepository.findById(starId.trim())
            .map(this::toStarDetailDto);
}

/**
 * Convert a Star entity into the DTO used by the single star page.
 *
 * Mapping performed:
 * - Star basic fields: id, name, birthYear
 * - Related Movie entities -> List<MovieSummaryDto>
 *
 * Return:
 * - StarDtoDetail
 */
private StarDtoDetail toStarDetailDto(Star star) {
    List<MovieSummaryDto> movies = star.getMovies()
            .stream()
            .map(movie -> {
                Double ratingValue = movie.getRating() != null && movie.getRating().getRating() != null
                        ? movie.getRating().getRating().doubleValue()
                        : null;

                return new MovieSummaryDto(
                        movie.getId(),
                        movie.getTitle(),
                        movie.getYear(),
                        movie.getDirector(),
                        ratingValue
                );
            })
            .toList();

    return new StarDtoDetail(
            star.getId(),
            star.getName(),
            star.getBirthYear(),
            movies
    );
}


/**
     * Build a Pageable object used by JPA repositories.
     *
     * Purpose:
     * - Centralize page, pageSize, and sorting logic in one place.
     * - Keep browse methods smaller and easier to read.
     *
     * Rules applied here:
     * - page defaults to 0 if null or negative.
     * - pageSize defaults to 10 if null or less than 1.
     * - sortDirection defaults to ASC unless "desc" is explicitly passed.
     * - if sortBy == "rating", sort primarily by rating and secondarily by title.
     * - otherwise, sort primarily by title and secondarily by id.
     *
     *
     * Return:
     * - Pageable object used directly by repository methods.
     */
    @SuppressWarnings("unused")
    private Pageable buildPageable(String sortBy, String sortDirection, Integer page, Integer pageSize) {
        int pg = Math.max(0, page == null ? 0 : page);
        int sz = Math.max(1, pageSize == null ? 10 : pageSize);

        Sort.Direction direction =
                "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;

        Sort sort;
        if ("rating".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(
                    new Sort.Order(direction, "rating.rating"),
                    new Sort.Order(Sort.Direction.ASC, "title")
            );
        } else {
            sort = Sort.by(
                    new Sort.Order(direction, "title"),
                    new Sort.Order(Sort.Direction.ASC, "id")
            );
        }

        return PageRequest.of(pg, sz, sort);
    }

    /**
     * Normalize title-character browse input.
     *
     * Purpose:
     * - Ensure the browse-by-title endpoint always works with exactly one character.
     * - Prevent accidental empty input.
     *
     * Behavior:
     * - Throws IllegalArgumentException if input is null or blank.
     * - Returns only the first character if a longer string is passed.
     *
     */
    private String normalizeFirstChar(String firstChar) {
        if (firstChar == null || firstChar.isBlank()) {
            throw new IllegalArgumentException("firstChar is required");
        }
        return firstChar.substring(0, 1);
    }

    /**
     * Convert a Movie entity into the DTO used by browse endpoints.
     *
     * Purpose:
     * - Flatten the entity into API-friendly output.
     * - Return only the fields needed by the movie list page.
     *
     * Mapping performed:
     * - Movie basic fields: id, title, year, director
     * - Rating entity -> Double rating value
     * - Genre entities -> List<GenreDto>
     * - Star entities -> List<StarDto>
     *
     * Null handling:
     * - If movie rating is absent, ratingValue becomes null.
     *
     * Return:
     * - MovieBrowseDto
     */
       private MovieBrowseDto toMovieBrowseDto(Movie movie) {
        List<GenreDto> genres = movie.getGenres()
                .stream()
                .map(g -> new GenreDto(g.getId(), g.getName()))
                .toList();

        List<StarDto> stars = movie.getStars()
                .stream()
                .map(s -> new StarDto(s.getId(), s.getName()))
                .toList();

        Double ratingValue = movie.getRating() != null && movie.getRating().getRating() != null
                ? movie.getRating().getRating().doubleValue()
                : null;

        return new MovieBrowseDto(
                movie.getId(),
                movie.getTitle(),
                movie.getYear(),
                movie.getDirector(),
                ratingValue,
                genres,
                stars
        );
    }


private String normalizeText(String value) {
    if (value == null || value.isBlank()) {
        return null;
    }

    return value.trim();
}








}