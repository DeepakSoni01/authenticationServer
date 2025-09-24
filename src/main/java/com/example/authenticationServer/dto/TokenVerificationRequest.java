package com.example.authenticationServer.dto;
import jakarta.validation.constraints.NotBlank;

public class TokenVerificationRequest {

    @NotBlank(message = "Token is required")
    private String token;

    public TokenVerificationRequest() {}

    public TokenVerificationRequest(String token) {
        this.token = token;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}

