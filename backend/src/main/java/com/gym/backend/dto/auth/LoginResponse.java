package com.gym.backend.dto.auth;

public class LoginResponse {
    private String token;
    private long expiresIn;
    private AuthUser user;

    public LoginResponse() {
    }

    public LoginResponse(String token, long expiresIn, AuthUser user) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public AuthUser getUser() {
        return user;
    }

    public void setUser(AuthUser user) {
        this.user = user;
    }
}
