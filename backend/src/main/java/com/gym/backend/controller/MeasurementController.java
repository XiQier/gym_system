package com.gym.backend.controller;

import com.gym.backend.common.ApiResponse;
import com.gym.backend.common.PageResponse;
import com.gym.backend.dto.measurement.MeasurementCreateRequest;
import com.gym.backend.dto.measurement.MeasurementImportResult;
import com.gym.backend.dto.measurement.MeasurementListItem;
import com.gym.backend.dto.measurement.MeasurementUpdateRequest;
import com.gym.backend.service.MeasurementService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Collections;

@RestController
@RequestMapping("/api/v1/measurements")
public class MeasurementController {
    private final MeasurementService measurementService;

    public MeasurementController(MeasurementService measurementService) {
        this.measurementService = measurementService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MEASUREMENT_READ')")
    public ApiResponse<PageResponse<MeasurementListItem>> list(
            @RequestParam("page") int page,
            @RequestParam("size") int size,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Page<MeasurementListItem> result = measurementService.list(page, size, keyword, from, to);
        return ApiResponse.success(new PageResponse<>(result.getContent(), page, size, result.getTotalElements()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MEASUREMENT_WRITE')")
    public ApiResponse<java.util.Map<String, Long>> create(@Valid @RequestBody MeasurementCreateRequest request) {
        Long id = measurementService.create(request);
        return ApiResponse.success(Collections.singletonMap("id", id));
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('MEASUREMENT_WRITE')")
    public ApiResponse<MeasurementImportResult> importCsv(@RequestParam("file") MultipartFile file) throws Exception {
        return ApiResponse.success(measurementService.importCsv(file.getInputStream()));
    }

    @PostMapping(value = "/import/excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('MEASUREMENT_WRITE')")
    public ApiResponse<MeasurementImportResult> importExcel(@RequestParam("file") MultipartFile file) throws Exception {
        return ApiResponse.success(measurementService.importExcel(file.getInputStream()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MEASUREMENT_WRITE')")
    public ApiResponse<Boolean> update(@PathVariable("id") Long id, @RequestBody MeasurementUpdateRequest request) {
        return ApiResponse.success(measurementService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MEASUREMENT_WRITE')")
    public ApiResponse<Boolean> delete(@PathVariable("id") Long id) {
        return ApiResponse.success(measurementService.delete(id));
    }

    @GetMapping(value = "/export", produces = "text/csv")
    @PreAuthorize("hasAuthority('MEASUREMENT_READ')")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        byte[] csv = measurementService.exportCsv(from, to).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("measurements.csv", StandardCharsets.UTF_8)
                                .build()
                                .toString()
                )
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv);
    }
}
