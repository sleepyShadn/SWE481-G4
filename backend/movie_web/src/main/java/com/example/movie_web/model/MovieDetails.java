package com.example.movie_web.model;

import java.util.List;

public class MovieDetails {
    private String id;
    private String title;
    private int year;
    private String director;
    private List<String> genres;
    private double rating;
    private List<StarDetails>stars;

    public MovieDetails() {}

    public MovieDetails(String id, String title, int year, String director,
                        List<String> genres, double rating, List<StarDetails> stars) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.director = director;
        this.genres = genres;
        this.rating = rating;
        this.stars = stars;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public int getYear() { return year; }
    public String getDirector() { return director; }
    public List<String> getGenres() { return genres; }
    public double getRating() { return rating; }
    public List<StarDetails> getStars() { return stars; }

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setYear(int year) { this.year = year; }
    public void setDirector(String director) { this.director = director; }
    public void setGenres(List<String> genres) { this.genres = genres; }
    public void setRating(double rating) { this.rating = rating; }
    public void setStars(List<StarDetails> stars) { this.stars = stars; }
}