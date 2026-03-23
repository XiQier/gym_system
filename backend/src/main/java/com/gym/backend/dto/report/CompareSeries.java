package com.gym.backend.dto.report;

import java.util.List;

public class CompareSeries {
    private String name;
    private List<Double> data;

    public CompareSeries() {
    }

    public CompareSeries(String name, List<Double> data) {
        this.name = name;
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Double> getData() {
        return data;
    }

    public void setData(List<Double> data) {
        this.data = data;
    }
}
