package com.example.movie_web.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ratings")
@Getter
@Setter
@NoArgsConstructor
public class Rating {

    @Id
    @Column(name = "movieid", length = 10)
    private String movieId;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "movieid")
    private Movie movie;

    @Column(name = "rating", nullable = false)
    private Float rating;

    @Column(name = "numvotes", nullable = false)
    private Integer numVotes;
}