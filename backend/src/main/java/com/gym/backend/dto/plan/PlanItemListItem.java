package com.gym.backend.dto.plan;

public class PlanItemListItem {
    private Long id;
    private Long planId;
    private String exercise;
    private Integer sets;
    private Integer reps;
    private String intensity;
    private String note;

    public PlanItemListItem() {
    }

    public PlanItemListItem(Long id, Long planId, String exercise, Integer sets, Integer reps, String intensity, String note) {
        this.id = id;
        this.planId = planId;
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
        this.intensity = intensity;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public String getExercise() {
        return exercise;
    }

    public void setExercise(String exercise) {
        this.exercise = exercise;
    }

    public Integer getSets() {
        return sets;
    }

    public void setSets(Integer sets) {
        this.sets = sets;
    }

    public Integer getReps() {
        return reps;
    }

    public void setReps(Integer reps) {
        this.reps = reps;
    }

    public String getIntensity() {
        return intensity;
    }

    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
