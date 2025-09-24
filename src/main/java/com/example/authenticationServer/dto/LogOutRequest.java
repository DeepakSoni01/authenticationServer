package com.example.authenticationServer.dto;
import jakarta.validation.constraints.NotBlank;

public class LogOutRequest {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;

    public LogOutRequest() {}

    public LogOutRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
}
