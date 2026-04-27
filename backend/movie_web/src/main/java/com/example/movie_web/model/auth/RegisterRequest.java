package com.example.movie_web.model.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class RegisterRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "Address is required")
    @Size(max = 200)
    private String address;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 50)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 20)
    private String password;

    @NotBlank(message = "Credit card ID is required")
    @Size(max = 20)
    private String creditCardId;

    @NotBlank(message = "Credit card first name is required")
    @Size(max = 50)
    private String creditCardFirstName;

    @NotBlank(message = "Credit card last name is required")
    @Size(max = 50)
    private String creditCardLastName;

    @NotNull(message = "Credit card expiration is required")
    private LocalDate creditCardExpiration;

    public RegisterRequest() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCreditCardId() {
        return creditCardId;
    }

    public void setCreditCardId(String creditCardId) {
        this.creditCardId = creditCardId;
    }

    public String getCreditCardFirstName() {
        return creditCardFirstName;
    }

    public void setCreditCardFirstName(String creditCardFirstName) {
        this.creditCardFirstName = creditCardFirstName;
    }

    public String getCreditCardLastName() {
        return creditCardLastName;
    }

    public void setCreditCardLastName(String creditCardLastName) {
        this.creditCardLastName = creditCardLastName;
    }

    public LocalDate getCreditCardExpiration() {
        return creditCardExpiration;
    }

    public void setCreditCardExpiration(LocalDate creditCardExpiration) {
        this.creditCardExpiration = creditCardExpiration;
    }
}