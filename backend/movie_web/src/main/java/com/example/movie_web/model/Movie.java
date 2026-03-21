package com.example.movie_web.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
@Getter
@Setter
@NoArgsConstructor
public class Movie {

    @Id
    @Column(name = "id", length = 10)
    private String id;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "director", nullable = false, length = 100)
    private String director;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "genres_in_movies",
        joinColumns = @JoinColumn(name = "movieid"),
        inverseJoinColumns = @JoinColumn(name = "genreid")
    )
    private List<Genre> genres = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "stars_in_movies",
        joinColumns = @JoinColumn(name = "movieid"),
        inverseJoinColumns = @JoinColumn(name = "starid")
    )
    private List<Star> stars = new ArrayList<>();

    @OneToOne(mappedBy = "movie", fetch = FetchType.LAZY)
    private Rating rating;
}