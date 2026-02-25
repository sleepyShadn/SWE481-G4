package com.example.movie_web.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "genres")
@Data //will generate getters, setters, toString, equals, and hashCode methods
public class Genre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 32)
    private String name;
}