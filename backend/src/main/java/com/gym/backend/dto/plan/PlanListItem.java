package com.gym.backend.dto.plan;

public class PlanListItem {
    private Long id;
    private Long memberId;
    private String memberName;
    private Long coachId;
    private String coachName;
    private String title;
    private String status;
    private Integer progressWeek;
    private Integer totalWeeks;
    private String referenceMeasurementDate;
    private Double referenceWeight;
    private Double referenceBodyFat;
    private Double referenceMuscleMass;
    private java.util.List<com.gym.backend.dto.plan.PlanItemListItem> items;

    public PlanListItem() {
    }

    public PlanListItem(Long id, Long memberId, String memberName, Long coachId, String coachName, String title, String status, Integer progressWeek, Integer totalWeeks, String referenceMeasurementDate, Double referenceWeight, Double referenceBodyFat, Double referenceMuscleMass, java.util.List<com.gym.backend.dto.plan.PlanItemListItem> items) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.coachId = coachId;
        this.coachName = coachName;
        this.title = title;
        this.status = status;
        this.progressWeek = progressWeek;
        this.totalWeeks = totalWeeks;
        this.referenceMeasurementDate = referenceMeasurementDate;
        this.referenceWeight = referenceWeight;
        this.referenceBodyFat = referenceBodyFat;
        this.referenceMuscleMass = referenceMuscleMass;
        this.items = items;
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

    public Long getCoachId() {
        return coachId;
    }

    public void setCoachId(Long coachId) {
        this.coachId = coachId;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getProgressWeek() {
        return progressWeek;
    }

    public void setProgressWeek(Integer progressWeek) {
        this.progressWeek = progressWeek;
    }

    public Integer getTotalWeeks() {
        return totalWeeks;
    }

    public void setTotalWeeks(Integer totalWeeks) {
        this.totalWeeks = totalWeeks;
    }

    public String getReferenceMeasurementDate() {
        return referenceMeasurementDate;
    }

    public void setReferenceMeasurementDate(String referenceMeasurementDate) {
        this.referenceMeasurementDate = referenceMeasurementDate;
    }

    public Double getReferenceWeight() {
        return referenceWeight;
    }

    public void setReferenceWeight(Double referenceWeight) {
        this.referenceWeight = referenceWeight;
    }

    public Double getReferenceBodyFat() {
        return referenceBodyFat;
    }

    public void setReferenceBodyFat(Double referenceBodyFat) {
        this.referenceBodyFat = referenceBodyFat;
    }

    public Double getReferenceMuscleMass() {
        return referenceMuscleMass;
    }

    public void setReferenceMuscleMass(Double referenceMuscleMass) {
        this.referenceMuscleMass = referenceMuscleMass;
    }

    public java.util.List<com.gym.backend.dto.plan.PlanItemListItem> getItems() {
        return items;
    }

    public void setItems(java.util.List<com.gym.backend.dto.plan.PlanItemListItem> items) {
        this.items = items;
    }
}
