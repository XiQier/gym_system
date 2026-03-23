package com.gym.backend.dto.auth;

public class AuthUser {
    private Long id;
    private String name;
    private String role;
    private String phone;

    public AuthUser() {
    }

    public AuthUser(Long id, String name, String role, String phone) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
