package com.gym.backend.controller;

import com.gym.backend.common.ApiResponse;
import com.gym.backend.common.PageResponse;
import com.gym.backend.dto.plan.PlanCreateRequest;
import com.gym.backend.dto.plan.PlanListItem;
import com.gym.backend.dto.plan.PlanUpdateRequest;
import com.gym.backend.service.PlanService;
import jakarta.validation.Valid;
import java.util.Collections;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {
    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PLAN_READ')")
    public ApiResponse<PageResponse<PlanListItem>> list(
            @RequestParam("page") int page,
            @RequestParam("size") int size,
            @RequestParam(value = "status", required = false) String status) {
        Page<PlanListItem> result = planService.listPlans(page, size, status);
        return ApiResponse.success(new PageResponse<>(result.getContent(), page, size, result.getTotalElements()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PLAN_WRITE')")
    public ApiResponse<java.util.Map<String, Long>> create(@Valid @RequestBody PlanCreateRequest request) {
        Long id = planService.createPlan(request);
        return ApiResponse.success(Collections.singletonMap("id", id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PLAN_WRITE')")
    public ApiResponse<Boolean> update(@PathVariable("id") Long id, @RequestBody PlanUpdateRequest request) {
        return ApiResponse.success(planService.updatePlan(id, request));
    }
}
