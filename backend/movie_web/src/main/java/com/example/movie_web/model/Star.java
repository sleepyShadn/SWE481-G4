package com.example.movie_web.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stars")
@Getter
@Setter
@NoArgsConstructor
public class Star {

    @Id
    @Column(name = "id", length = 10)
    private String id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "birthyear")
    private Integer birthYear;

    @JsonIgnore
    @ManyToMany(mappedBy = "stars", fetch = FetchType.LAZY)
    private List<Movie> movies = new ArrayList<>();
}