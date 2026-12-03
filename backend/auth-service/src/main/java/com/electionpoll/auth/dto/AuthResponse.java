package com.electionpoll.auth.dto;

public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String voterId;
    private String message;

    public AuthResponse(String accessToken, String refreshToken, String voterId, String message) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.voterId = voterId;
        this.message = message;
    }

    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public String getVoterId() { return voterId; }
    public String getMessage() { return message; }
}
