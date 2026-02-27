package com.example.movie_web.model;

import java.util.List;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movies")
@Data //will generate getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    @Id
    private String id; 

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false, length = 100)
    private String director;

    // genres_in_movies table
    @ManyToMany
    @JoinTable(
        name = "genres_in_movies",
        joinColumns = @JoinColumn(name = "movieId"),
        inverseJoinColumns = @JoinColumn(name = "genreId")
    )
    private List<Genre> genres;

    // stars_in_movies table
    @ManyToMany
    @JoinTable(
        name = "stars_in_movies",
        joinColumns = @JoinColumn(name = "movieId"),
        inverseJoinColumns = @JoinColumn(name = "starId")
    )
    
    private List<Star> stars;
    @OneToOne(mappedBy = "movie", fetch = FetchType.LAZY)
private Rating rating;

}