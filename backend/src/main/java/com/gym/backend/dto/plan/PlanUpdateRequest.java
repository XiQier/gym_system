package com.gym.backend.dto.plan;

import com.gym.backend.domain.PlanStatus;

public class PlanUpdateRequest {
    private PlanStatus status;
    private String note;
    private Integer progressWeek;
    private String goal;
    private java.time.LocalDate endDate;

    public PlanStatus getStatus() {
        return status;
    }

    public void setStatus(PlanStatus status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Integer getProgressWeek() {
        return progressWeek;
    }

    public void setProgressWeek(Integer progressWeek) {
        this.progressWeek = progressWeek;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public java.time.LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(java.time.LocalDate endDate) {
        this.endDate = endDate;
    }
}
