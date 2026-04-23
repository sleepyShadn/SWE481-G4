package com.example.movie_web.dto;
// Lomok not working currntly, so manually adding constructor and getters

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MovieSummaryDto {
    private String id;
    private String title;
    private Integer year;
    private String director;
    private Double rating;

    // public MovieSummaryDto(String id, String title, Integer year, String director, Double rating) {
    //     this.id = id;
    //     this.title = title;
    //     this.year = year;
    //     this.director = director;
    //     this.rating = rating;
    // }

    // public MovieSummaryDto() {} 
}