package com.gym.backend.dto.report;

import java.util.List;

public class TrendResponse {
    private List<String> labels;
    private List<Double> series;

    public TrendResponse() {
    }

    public TrendResponse(List<String> labels, List<Double> series) {
        this.labels = labels;
        this.series = series;
    }

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public List<Double> getSeries() {
        return series;
    }

    public void setSeries(List<Double> series) {
        this.series = series;
    }
}
