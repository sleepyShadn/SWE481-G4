package com.example.movie_web.models;

import java.time.LocalDate;

public class CreditCard {
    private String id;              // varchar(20) PRIMARY KEY
    private String firstName;       // varchar(50)
    private String lastName;        // varchar(50)
    private LocalDate expiration;   // date

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getExpiration() { return expiration; }
    public void setExpiration(LocalDate expiration) { this.expiration = expiration; }
}
