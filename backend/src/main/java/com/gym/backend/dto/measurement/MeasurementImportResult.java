package com.gym.backend.dto.measurement;

import java.util.List;

public class MeasurementImportResult {
    private int successCount;
    private int failCount;
    private List<String> errors;

    public MeasurementImportResult(int successCount, int failCount, List<String> errors) {
        this.successCount = successCount;
        this.failCount = failCount;
        this.errors = errors;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public List<String> getErrors() {
        return errors;
    }
}
