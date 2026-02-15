package com.example.movie_web.model;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Table(name = "ratings")
@Data //will generate getters, setters, toString, equals, and hashCode methods
public class Rating {
    @Id
    @Column(name = "movieid")
    private String movieId;

    private Float rating;

    @Column(name = "numvotes")
    private Integer numVotes;
}