package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ratings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rating {
    @Id
    @Column(name = "movieId")
    private Integer movieId;

    @Column(nullable = false)
    private Double rating;

    @Column(nullable = false)
    private Integer numVotes;

    @OneToOne(mappedBy = "rating")
    private Movie movie;
}
