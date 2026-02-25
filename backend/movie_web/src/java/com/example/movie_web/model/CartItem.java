package com.example.movie_web.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class CartItem {

    @NotBlank
    private String movieId;

    @Min(1)
    private Integer quantity;

    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
