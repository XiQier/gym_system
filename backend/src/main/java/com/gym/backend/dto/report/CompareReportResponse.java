package com.gym.backend.dto.report;

import java.util.List;

public class CompareReportResponse {
    private List<String> labels;
    private List<CompareSeries> series;

    public CompareReportResponse() {
    }

    public CompareReportResponse(List<String> labels, List<CompareSeries> series) {
        this.labels = labels;
        this.series = series;
    }

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public List<CompareSeries> getSeries() {
        return series;
    }

    public void setSeries(List<CompareSeries> series) {
        this.series = series;
    }
}
