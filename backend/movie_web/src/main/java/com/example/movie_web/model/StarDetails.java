package com.example.movie_web.model;
import com.example.movie_web.model.MovieDetails;

import java.util.List;

public class StarDetails {
    private String id;
    private String name;
    private int birthYear;
    private List<MovieDetails> movies;

    public StarDetails() {}

    public StarDetails(String id, String name, int birthYear, List<MovieDetails> movies) {
        this.id = id;
        this.name = name;
        this.birthYear = birthYear;
        this.movies = movies;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getBirthYear() { return birthYear; }
    public List<MovieDetails> getMovies() { return movies; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setBirthYear(int birthYear) { this.birthYear = birthYear; }
    public void setMovies(List<MovieDetails> movies) { this.movies = movies; }
}