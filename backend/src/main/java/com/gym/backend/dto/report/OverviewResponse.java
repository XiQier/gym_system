package com.gym.backend.dto.report;

public class OverviewResponse {
    private long newMembers;
    private long pendingMeasurements;
    private double trainingCompletionRate;
    private long alerts;

    public OverviewResponse() {
    }

    public OverviewResponse(long newMembers, long pendingMeasurements, double trainingCompletionRate, long alerts) {
        this.newMembers = newMembers;
        this.pendingMeasurements = pendingMeasurements;
        this.trainingCompletionRate = trainingCompletionRate;
        this.alerts = alerts;
    }

    public long getNewMembers() {
        return newMembers;
    }

    public void setNewMembers(long newMembers) {
        this.newMembers = newMembers;
    }

    public long getPendingMeasurements() {
        return pendingMeasurements;
    }

    public void setPendingMeasurements(long pendingMeasurements) {
        this.pendingMeasurements = pendingMeasurements;
    }

    public double getTrainingCompletionRate() {
        return trainingCompletionRate;
    }

    public void setTrainingCompletionRate(double trainingCompletionRate) {
        this.trainingCompletionRate = trainingCompletionRate;
    }

    public long getAlerts() {
        return alerts;
    }

    public void setAlerts(long alerts) {
        this.alerts = alerts;
    }
}
