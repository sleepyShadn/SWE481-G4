package com.example.movie_web;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class MovieWebApplication {

    static {
        loadEnvironmentVariables();
    }

    public static void main(String[] args) {
        SpringApplication.run(MovieWebApplication.class, args);
    }


    
    private static void loadEnvironmentVariables() {
        Dotenv dotenv = Dotenv.configure()
                .directory("../../config")
                .filename(".env")
                .ignoreIfMissing()
                .load();

        dotenv.entries().forEach(entry -> {
            if (System.getProperty(entry.getKey()) == null) {
                System.setProperty(entry.getKey(), entry.getValue());
            }
        });
    }
}