package com.gym.backend.dto.measurement;

public class MeasurementListItem {
    private Long id;
    private Long memberId;
    private String memberName;
    private Long createdById;
    private String date;
    private Double weight;
    private Double bodyFat;
    private Double muscleMass;

    public MeasurementListItem() {
    }

    public MeasurementListItem(Long id, Long memberId, String memberName, Long createdById, String date, Double weight, Double bodyFat, Double muscleMass) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.createdById = createdById;
        this.date = date;
        this.weight = weight;
        this.bodyFat = bodyFat;
        this.muscleMass = muscleMass;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getBodyFat() {
        return bodyFat;
    }

    public void setBodyFat(Double bodyFat) {
        this.bodyFat = bodyFat;
    }

    public Double getMuscleMass() {
        return muscleMass;
    }

    public void setMuscleMass(Double muscleMass) {
        this.muscleMass = muscleMass;
    }
}
