package com.gym.backend.controller;

import com.gym.backend.common.ApiResponse;
import com.gym.backend.dto.plan.PlanItemCreateRequest;
import com.gym.backend.dto.plan.PlanItemListItem;
import com.gym.backend.dto.plan.PlanItemUpdateRequest;
import com.gym.backend.service.PlanItemService;
import jakarta.validation.Valid;
import java.util.Collections;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/plan-items")
public class PlanItemController {
    private final PlanItemService planItemService;

    public PlanItemController(PlanItemService planItemService) {
        this.planItemService = planItemService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PLAN_READ')")
    public ApiResponse<List<PlanItemListItem>> listByPlan(@RequestParam("planId") Long planId) {
        return ApiResponse.success(planItemService.listByPlan(planId));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PLAN_WRITE')")
    public ApiResponse<java.util.Map<String, Long>> create(@Valid @RequestBody PlanItemCreateRequest request) {
        Long id = planItemService.create(request);
        return ApiResponse.success(Collections.singletonMap("id", id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PLAN_WRITE')")
    public ApiResponse<Boolean> update(@PathVariable("id") Long id, @RequestBody PlanItemUpdateRequest request) {
        return ApiResponse.success(planItemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PLAN_WRITE')")
    public ApiResponse<Boolean> delete(@PathVariable("id") Long id) {
        return ApiResponse.success(planItemService.delete(id));
    }
}
