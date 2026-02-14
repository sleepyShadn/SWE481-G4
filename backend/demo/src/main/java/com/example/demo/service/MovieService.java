package com.example.demo.service;

import com.example.demo.model.Genre;
import com.example.demo.model.Movie;
import com.example.demo.model.Star;
import com.example.demo.repository.GenreRepository;
import com.example.demo.repository.MovieRepository;
import com.example.demo.service.dto.movie.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;

    public MovieService(MovieRepository movieRepository, GenreRepository genreRepository) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
    }

    private MovieResponse convertToMovieResponse(Movie movie) {
        List<GenreResponse> genres = movie.getGenres().stream()
                .map(g -> new GenreResponse(g.getId(), g.getName()))
                .collect(Collectors.toList());

        List<StarResponse> stars = movie.getStars().stream()
                .map(s -> new StarResponse(s.getId(), s.getName()))
                .collect(Collectors.toList());

        Double rating = (movie.getRating() != null) ? movie.getRating().getRating() : null;

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getYear(),
                movie.getDirector(),
                rating,
                genres,
                stars
        );
    }


    public PagedResponse<MovieResponse> searchMovies(
            String title,
            Integer year,
            String director,
            String star,
            String sortBy,
            String sortDirection,
            Integer page,
            Integer pageSize
    ) {
        // Validate defaults
        if (sortBy == null) sortBy = "title";
        if (sortDirection == null) sortDirection = "asc";
        if (page == null) page = 0;
        if (pageSize == null) pageSize = 10;

        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        
        Sort sort;
        if ("rating".equalsIgnoreCase(sortBy)) {
            // Default to title sorting for database query
            sort = Sort.by(Sort.Direction.ASC, "title");
        } else {
            sort = Sort.by(direction, sortBy);
        }
        
        PageRequest pageRequest = PageRequest.of(page, pageSize, sort);

        Page<Movie> movies = movieRepository.searchMovies(title, year, director, star, pageRequest);

        List<MovieResponse> content = movies.getContent().stream()
                .map(this::convertToMovieResponse)
                .collect(Collectors.toList());

        // Apply rating sorting if requested
        if ("rating".equalsIgnoreCase(sortBy)) {
            content.sort((m1, m2) -> {
                double rating1 = m1.rating() != null ? m1.rating() : 0.0;
                double rating2 = m2.rating() != null ? m2.rating() : 0.0;
                int result = Double.compare(rating1, rating2);
                return sortDirection.equalsIgnoreCase("desc") ? -result : result;
            });
        }

        return new PagedResponse<>(
                content,
                page,
                pageSize,
                movies.getTotalElements(),
                movies.getTotalPages()
        );
    }

   
    public List<GenreResponse> getGenres() {
        return genreRepository.findAll().stream()
                .map(g -> new GenreResponse(g.getId(), g.getName()))
                .collect(Collectors.toList());
    }


    public PagedResponse<MovieResponse> getMoviesByGenre(
            Integer genreId,
            Integer page,
            Integer pageSize
    ) {
        if (page == null) page = 0;
        if (pageSize == null) pageSize = 10;

        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by("title").ascending());

        Page<Movie> movies = movieRepository.findByGenre(genreId, pageRequest);

        List<MovieResponse> content = movies.getContent().stream()
                .map(this::convertToMovieResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(
                content,
                page,
                pageSize,
                movies.getTotalElements(),
                movies.getTotalPages()
        );
    }

    public PagedResponse<MovieResponse> getMoviesByTitleChar(
            String firstChar,
            Integer page,
            Integer pageSize
    ) {
        if (page == null) page = 0;
        if (pageSize == null) pageSize = 10;

        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by("title").ascending());

        Page<Movie> movies = movieRepository.findByTitleStartsWithIgnoreCase(firstChar, pageRequest);

        List<MovieResponse> content = movies.getContent().stream()
                .map(this::convertToMovieResponse)
                .collect(Collectors.toList());

        return new PagedResponse<>(
                content,
                page,
                pageSize,
                movies.getTotalElements(),
                movies.getTotalPages()
        );
    }

 
    public MovieResponse getMovieById(Integer id) {
        Movie movie = movieRepository.findByIdWithDetails(id).orElse(null);
        return (movie != null) ? convertToMovieResponse(movie) : null;
    }

    
    public List<String> getTitleCharacters() {
        List<Movie> allMovies = movieRepository.findAll();
        
        return allMovies.stream()
                .map(m -> m.getTitle().substring(0, 1).toUpperCase())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
