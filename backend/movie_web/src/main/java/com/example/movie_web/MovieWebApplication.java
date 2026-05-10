package com.example.movie_web;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class MovieWebApplication {

  public static void main(String[] args) {

    Dotenv dotenv = Dotenv.configure()
        .directory("../../config")   
        .filename(".env")
        .ignoreIfMissing()
        .load();

    dotenv.entries().forEach(e -> System.setProperty(e.getKey(), e.getValue()));



    SpringApplication.run(MovieWebApplication.class, args);
  }
}
