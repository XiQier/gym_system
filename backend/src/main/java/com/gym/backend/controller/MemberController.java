package com.gym.backend.controller;

import com.gym.backend.common.ApiResponse;
import com.gym.backend.common.PageResponse;
import com.gym.backend.dto.member.MemberCreateRequest;
import com.gym.backend.dto.member.MemberDetailResponse;
import com.gym.backend.dto.member.MemberListItem;
import com.gym.backend.dto.member.MemberUpdateRequest;
import com.gym.backend.dto.measurement.MeasurementListItem;
import com.gym.backend.service.MemberService;
import com.gym.backend.service.MeasurementService;
import jakarta.validation.Valid;
import java.util.Collections;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {
    private final MemberService memberService;
    private final MeasurementService measurementService;

    public MemberController(MemberService memberService, MeasurementService measurementService) {
        this.memberService = memberService;
        this.measurementService = measurementService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MEMBER_READ')")
    public ApiResponse<PageResponse<MemberListItem>> listMembers(
            @RequestParam("page") int page,
            @RequestParam("size") int size,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "status", required = false) String status) {
        Page<MemberListItem> result = memberService.listMembers(page, size, keyword, status);
        return ApiResponse.success(new PageResponse<>(result.getContent(), page, size, result.getTotalElements()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MEMBER_WRITE')")
    public ApiResponse<java.util.Map<String, Long>> create(@Valid @RequestBody MemberCreateRequest request) {
        Long id = memberService.create(request);
        return ApiResponse.success(Collections.singletonMap("id", id));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MEMBER_READ')")
    public ApiResponse<MemberDetailResponse> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(memberService.getDetail(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MEMBER_WRITE')")
    public ApiResponse<Boolean> update(@PathVariable("id") Long id, @RequestBody MemberUpdateRequest request) {
        return ApiResponse.success(memberService.update(id, request));
    }

    @GetMapping("/{id}/measurements")
    @PreAuthorize("hasAuthority('MEASUREMENT_READ')")
    public ApiResponse<java.util.List<MeasurementListItem>> memberMeasurements(@PathVariable("id") Long id) {
        return ApiResponse.success(measurementService.listMemberMeasurements(id));
    }
}
