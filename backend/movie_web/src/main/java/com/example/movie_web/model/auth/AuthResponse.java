package com.example.movie_web.model.auth;

public class AuthResponse {
    private String token;
    private String type;
    private int expiresIn;
    private UserResponse user;

    public AuthResponse() {}

    public AuthResponse(String token, String type, int expiresIn, UserResponse user) {
        this.token = token;
        this.type = type;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getExpiresIn() { return expiresIn; }
    public void setExpiresIn(int expiresIn) { this.expiresIn = expiresIn; }

    public UserResponse getUser() { return user; }
    public void setUser(UserResponse user) { this.user = user; }
}
