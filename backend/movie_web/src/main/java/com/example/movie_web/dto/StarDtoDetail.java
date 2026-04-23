package com.example.movie_web.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
// Lomok not working currntly, so manually adding constructor and getters

@Getter
@AllArgsConstructor
public class StarDtoDetail {
    private String id;
    private String name;
    private Integer birthYear;
    private List<MovieSummaryDto> movies;

    // public StarDtoDetail(String id, String name, Integer birthYear, List<MovieSummaryDto> movies) {
    //     this.id = id;
    //     this.name = name;
    //     this.birthYear = birthYear;
    //     this.movies = movies;
    // }

    // public StarDtoDetail() {}
}