package com.gym.backend.service;

import com.gym.backend.domain.Member;
import com.gym.backend.domain.PlanStatus;
import com.gym.backend.domain.TrainingPlan;
import com.gym.backend.domain.User;
import com.gym.backend.dto.plan.PlanCreateRequest;
import com.gym.backend.dto.plan.PlanListItem;
import com.gym.backend.dto.plan.PlanUpdateRequest;
import com.gym.backend.dto.plan.PlanItemListItem;
import com.gym.backend.domain.Measurement;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.PlanItemRepository;
import com.gym.backend.repository.TrainingPlanRepository;
import com.gym.backend.repository.UserRepository;
import java.time.format.DateTimeFormatter;
import com.gym.backend.security.SecurityUtils;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class PlanService {
    private final TrainingPlanRepository planRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final PlanItemRepository planItemRepository;
    private final MeasurementRepository measurementRepository;

    public PlanService(TrainingPlanRepository planRepository,
                       MemberRepository memberRepository,
                       UserRepository userRepository,
                       PlanItemRepository planItemRepository,
                       MeasurementRepository measurementRepository) {
        this.planRepository = planRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.planItemRepository = planItemRepository;
        this.measurementRepository = measurementRepository;
    }

    public Page<PlanListItem> listPlans(int page, int size, String status) {
        PageRequest pageable = PageRequest.of(page - 1, size);
        Page<TrainingPlan> plans;
        Long currentUserId = SecurityUtils.getCurrentUserId();
        PlanStatus planStatus = normalizeStatus(status);

        if (SecurityUtils.isAdmin()) {
            plans = planStatus == null ? planRepository.findAll(pageable) : planRepository.findByStatus(planStatus, pageable);
        } else if (SecurityUtils.isCoach()) {
            if (currentUserId == null) {
                throw new IllegalArgumentException("当前用户不存在");
            }
            plans = planStatus == null
                    ? planRepository.findByCoach_Id(currentUserId, pageable)
                    : planRepository.findByCoach_IdAndStatus(currentUserId, planStatus, pageable);
        } else if (SecurityUtils.isMember()) {
            if (currentUserId == null) {
                throw new IllegalArgumentException("当前用户不存在");
            }
            plans = planStatus == null
                    ? planRepository.findByMember_UserId(currentUserId, pageable)
                    : planRepository.findByMember_UserIdAndStatus(currentUserId, planStatus, pageable);
        } else {
            throw new IllegalArgumentException("当前角色无权查看训练计划");
        }
        return plans.map(plan -> {
            validateAccess(plan, currentUserId);
            List<PlanItemListItem> items = planItemRepository.findByPlan_Id(plan.getId()).stream()
                    .map(item -> new PlanItemListItem(
                            item.getId(),
                            plan.getId(),
                            item.getExercise(),
                            item.getSets(),
                            item.getReps(),
                            item.getIntensity(),
                            item.getNote()
                    ))
                    .collect(Collectors.toList());
            return new PlanListItem(
                    plan.getId(),
                    plan.getMember().getId(),
                    plan.getMember().getName(),
                    plan.getCoach().getId(),
                    plan.getCoach().getName(),
                    plan.getTitle(),
                    plan.getStatus().name(),
                    plan.getProgressWeek(),
                    plan.getTotalWeeks(),
                    plan.getReferenceMeasurementDate() == null ? null : plan.getReferenceMeasurementDate().format(DateTimeFormatter.ISO_DATE),
                    plan.getReferenceWeight(),
                    plan.getReferenceBodyFat(),
                    plan.getReferenceMuscleMass(),
                    items
            );
        });
    }

    public Long createPlan(PlanCreateRequest request) {
        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException("会员不存在"));
        User coach = userRepository.findById(request.getCoachId())
                .orElseThrow(() -> new IllegalArgumentException("教练不存在"));
        TrainingPlan plan = new TrainingPlan();
        plan.setMember(member);
        plan.setCoach(coach);
        plan.setTitle(request.getTitle());
        plan.setStartDate(request.getStartDate());
        plan.setTotalWeeks(request.getTotalWeeks());
        plan.setGoal(request.getGoal());
        applyLatestMeasurementReference(plan, member.getId());
        TrainingPlan saved = planRepository.save(plan);
        return saved.getId();
    }

    public boolean updatePlan(Long id, PlanUpdateRequest request) {
        TrainingPlan plan = planRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("计划不存在"));
        if (plan.getStatus() == PlanStatus.ARCHIVED) {
            throw new IllegalArgumentException("已归档计划不可编辑");
        }
        if (request.getStatus() != null) {
            plan.setStatus(request.getStatus());
        }
        if (request.getNote() != null) {
            plan.setNote(request.getNote());
        }
        if (request.getProgressWeek() != null) {
            plan.setProgressWeek(request.getProgressWeek());
        }
        if (request.getGoal() != null) {
            plan.setGoal(request.getGoal());
        }
        if (request.getEndDate() != null) {
            plan.setEndDate(request.getEndDate());
        }
        planRepository.save(plan);
        return true;
    }

    private void validateAccess(TrainingPlan plan, Long currentUserId) {
        if (currentUserId == null || SecurityUtils.isAdmin()) {
            return;
        }
        if (SecurityUtils.isMember()) {
            Member member = plan.getMember();
            if (member.getUserId() == null || !member.getUserId().equals(currentUserId)) {
                throw new IllegalArgumentException("无权限查看该会员计划");
            }
            return;
        }
        if (SecurityUtils.isCoach()) {
            if (plan.getCoach() == null || !plan.getCoach().getId().equals(currentUserId)) {
                throw new IllegalArgumentException("无权限查看该会员计划");
            }
        }
    }

    public void syncPlanReferencesForMember(Long memberId) {
        List<TrainingPlan> plans = planRepository.findByMember_Id(memberId);
        for (TrainingPlan plan : plans) {
            applyLatestMeasurementReference(plan, memberId);
        }
        planRepository.saveAll(plans);
    }

    private void applyLatestMeasurementReference(TrainingPlan plan, Long memberId) {
        Measurement latestMeasurement = measurementRepository.findTopByMember_IdOrderByDateDescIdDesc(memberId).orElse(null);
        if (latestMeasurement == null) {
            plan.setReferenceMeasurementDate(null);
            plan.setReferenceWeight(null);
            plan.setReferenceBodyFat(null);
            plan.setReferenceMuscleMass(null);
            return;
        }
        plan.setReferenceMeasurementDate(latestMeasurement.getDate());
        plan.setReferenceWeight(latestMeasurement.getWeight());
        plan.setReferenceBodyFat(latestMeasurement.getBodyFat());
        plan.setReferenceMuscleMass(latestMeasurement.getMuscleMass());
    }

    private PlanStatus normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty() || "ALL".equalsIgnoreCase(status)) {
            return null;
        }
        return PlanStatus.valueOf(status.trim().toUpperCase());
    }
}
