package com.example.movie_web.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public class StarDtoDetail {
    private String id;
    private String name;
    private Integer birthYear;
    private List<MovieSummaryDto> movies;


}