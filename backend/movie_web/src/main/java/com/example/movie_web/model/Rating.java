package com.example.movie_web.model;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Table(name = "ratings")
@Data
public class Rating {

    @Id
    @Column(name = "movieid")
    private String movieId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "movieid")
    private Movie movie;

    private Float rating;

    @Column(name = "numvotes")
    private Integer numVotes;
}
