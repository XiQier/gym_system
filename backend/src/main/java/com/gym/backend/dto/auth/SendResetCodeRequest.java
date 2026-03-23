package com.gym.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;

public class SendResetCodeRequest {
    @NotBlank
    private String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
