package com.example.authenticationServer.dto;

import java.util.List;
import java.util.Date;

public class TokenVerificationResponse {
    private boolean valid;
    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private List<String> roles;
    private Date expiration;
    private Date issuedAt;

    public TokenVerificationResponse(boolean valid, Long userId, String email, String firstName,
                                     String lastName, List<String> roles, Date expiration, Date issuedAt) {
        this.valid = valid;
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.roles = roles;
        this.expiration = expiration;
        this.issuedAt = issuedAt;
    }

    // Getters and Setters
    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }

    public Date getExpiration() { return expiration; }
    public void setExpiration(Date expiration) { this.expiration = expiration; }

    public Date getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Date issuedAt) { this.issuedAt = issuedAt; }
}
