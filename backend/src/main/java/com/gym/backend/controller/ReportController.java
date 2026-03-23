package com.gym.backend.controller;

import com.gym.backend.common.ApiResponse;
import com.gym.backend.dto.report.CompareReportResponse;
import com.gym.backend.dto.report.OverviewResponse;
import com.gym.backend.dto.report.TrendResponse;
import com.gym.backend.service.ReportService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    public ApiResponse<OverviewResponse> overview() {
        return ApiResponse.success(reportService.overview());
    }

    @GetMapping("/body-fat-trend")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    public ApiResponse<TrendResponse> bodyFatTrend(@RequestParam(value = "range", required = false) String range) {
        return ApiResponse.success(reportService.bodyFatTrend(range));
    }

    @GetMapping("/member-activity")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    public ApiResponse<TrendResponse> memberActivity() {
        return ApiResponse.success(reportService.memberActivity());
    }

    @GetMapping("/compare")
    @PreAuthorize("hasAuthority('REPORT_READ')")
    public ApiResponse<CompareReportResponse> compare(
            @RequestParam("memberId") Long memberId,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam("compareFrom") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate compareFrom,
            @RequestParam("compareTo") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate compareTo) {
        return ApiResponse.success(reportService.compare(memberId, from, to, compareFrom, compareTo));
    }
}
