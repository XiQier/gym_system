package com.gym.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "training_plans")
public class TrainingPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coach_id", nullable = false)
    private User coach;

    @Column(nullable = false)
    private String title;

    private String goal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PlanStatus status = PlanStatus.ACTIVE;

    @Column(nullable = false)
    private Integer totalWeeks;

    @Column(nullable = false)
    private Integer progressWeek = 1;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    private String note;

    private LocalDate referenceMeasurementDate;

    private Double referenceWeight;

    private Double referenceBodyFat;

    private Double referenceMuscleMass;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public User getCoach() {
        return coach;
    }

    public void setCoach(User coach) {
        this.coach = coach;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public PlanStatus getStatus() {
        return status;
    }

    public void setStatus(PlanStatus status) {
        this.status = status;
    }

    public Integer getTotalWeeks() {
        return totalWeeks;
    }

    public void setTotalWeeks(Integer totalWeeks) {
        this.totalWeeks = totalWeeks;
    }

    public Integer getProgressWeek() {
        return progressWeek;
    }

    public void setProgressWeek(Integer progressWeek) {
        this.progressWeek = progressWeek;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDate getReferenceMeasurementDate() {
        return referenceMeasurementDate;
    }

    public void setReferenceMeasurementDate(LocalDate referenceMeasurementDate) {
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
