package com.gym.backend.controller;

import com.gym.backend.common.ApiResponse;
import com.gym.backend.dto.workspace.DashboardWorkspaceResponse;
import com.gym.backend.service.WorkspaceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workspace")
public class WorkspaceController {
    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardWorkspaceResponse> dashboard() {
        return ApiResponse.success(workspaceService.buildDashboard());
    }
}
