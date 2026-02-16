package com.example.movie_web.models;

import java.time.LocalDate;

public class Sale {
    private Integer id;         // AUTO_INCREMENT
    private Integer customerId; // FK customers.id
    private String movieId;     // varchar(10) FK movies.id
    private LocalDate saleDate; // date

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }

    public LocalDate getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }
}
