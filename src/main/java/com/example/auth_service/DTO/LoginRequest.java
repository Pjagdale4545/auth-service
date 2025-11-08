package com.example.auth_service.DTO;



public class LoginRequest {

    private String email;
    private String password;

    // Default constructor (needed for JSON deserialization)
    public LoginRequest() {}

    // Constructor for convenience (optional)
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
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
}
