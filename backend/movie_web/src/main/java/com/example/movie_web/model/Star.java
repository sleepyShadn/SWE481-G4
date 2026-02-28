package com.example.movie_web.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stars")
@Data //will generate getters, setters, toString, equals, and hashCode methods
@NoArgsConstructor
@AllArgsConstructor
public class Star {
    @Id
    private String id; 

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "birthyear") 
    private Integer birthYear;
}