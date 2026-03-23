package com.gym.backend.dto.measurement;

import com.alibaba.excel.annotation.ExcelProperty;
import java.time.LocalDate;

public class MeasurementImportRow {
    @ExcelProperty("memberId")
    private Long memberId;

    @ExcelProperty("date")
    private LocalDate date;

    @ExcelProperty("weight")
    private Double weight;

    @ExcelProperty("bodyFat")
    private Double bodyFat;

    @ExcelProperty("muscleMass")
    private Double muscleMass;

    @ExcelProperty("bmi")
    private Double bmi;

    @ExcelProperty("waistline")
    private Double waistline;

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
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

    public Double getBmi() {
        return bmi;
    }

    public void setBmi(Double bmi) {
        this.bmi = bmi;
    }

    public Double getWaistline() {
        return waistline;
    }

    public void setWaistline(Double waistline) {
        this.waistline = waistline;
    }
}
