package com.gym.backend.dto.member;

public class MemberUpdateRequest {
    private String name;
    private String phone;
    private String level;
    private String goal;
    private Double targetBodyFat;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public Double getTargetBodyFat() {
        return targetBodyFat;
    }

    public void setTargetBodyFat(Double targetBodyFat) {
        this.targetBodyFat = targetBodyFat;
    }
}
