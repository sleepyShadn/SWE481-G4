package com.example.movie_web.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.movie_web.model.Star;
@Repository
public interface StarRepository extends JpaRepository<Star, String> {
    // findById comes from JpaRepository
}
