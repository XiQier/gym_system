package com.gym.backend.dto.member;

public class MemberListItem {
    private Long id;
    private Long userId;
    private String name;
    private String phone;
    private String level;
    private String latestMeasurementDate;
    private String status;

    public MemberListItem() {
    }

    public MemberListItem(Long id, Long userId, String name, String phone, String level, String latestMeasurementDate, String status) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.level = level;
        this.latestMeasurementDate = latestMeasurementDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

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

    public String getLatestMeasurementDate() {
        return latestMeasurementDate;
    }

    public void setLatestMeasurementDate(String latestMeasurementDate) {
        this.latestMeasurementDate = latestMeasurementDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
