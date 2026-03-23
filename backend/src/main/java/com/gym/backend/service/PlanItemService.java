package com.gym.backend.service;

import com.gym.backend.domain.PlanItem;
import com.gym.backend.domain.PlanStatus;
import com.gym.backend.domain.TrainingPlan;
import com.gym.backend.dto.plan.PlanItemCreateRequest;
import com.gym.backend.dto.plan.PlanItemListItem;
import com.gym.backend.dto.plan.PlanItemUpdateRequest;
import com.gym.backend.repository.PlanItemRepository;
import com.gym.backend.repository.TrainingPlanRepository;
import com.gym.backend.security.SecurityUtils;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PlanItemService {
    private final PlanItemRepository planItemRepository;
    private final TrainingPlanRepository trainingPlanRepository;

    public PlanItemService(PlanItemRepository planItemRepository, TrainingPlanRepository trainingPlanRepository) {
        this.planItemRepository = planItemRepository;
        this.trainingPlanRepository = trainingPlanRepository;
    }

    public List<PlanItemListItem> listByPlan(Long planId) {
        TrainingPlan plan = trainingPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("计划不存在"));
        validateReadAccess(plan);
        return planItemRepository.findByPlan_Id(plan.getId()).stream()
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
    }

    public Long create(PlanItemCreateRequest request) {
        TrainingPlan plan = trainingPlanRepository.findById(request.getPlanId())
                .orElseThrow(() -> new IllegalArgumentException("计划不存在"));
        validateWriteAccess(plan);
        PlanItem item = new PlanItem();
        item.setPlan(plan);
        item.setExercise(request.getExercise());
        item.setSets(request.getSets());
        item.setReps(request.getReps());
        item.setIntensity(request.getIntensity());
        item.setNote(request.getNote());
        return planItemRepository.save(item).getId();
    }

    public boolean update(Long id, PlanItemUpdateRequest request) {
        PlanItem item = planItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("动作不存在"));
        validateWriteAccess(item.getPlan());
        if (request.getExercise() != null) item.setExercise(request.getExercise());
        if (request.getSets() != null) item.setSets(request.getSets());
        if (request.getReps() != null) item.setReps(request.getReps());
        if (request.getIntensity() != null) item.setIntensity(request.getIntensity());
        if (request.getNote() != null) item.setNote(request.getNote());
        planItemRepository.save(item);
        return true;
    }

    public boolean delete(Long id) {
        PlanItem item = planItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("动作不存在"));
        validateWriteAccess(item.getPlan());
        planItemRepository.deleteById(id);
        return true;
    }

    private void validateReadAccess(TrainingPlan plan) {
        if (SecurityUtils.isAdmin()) {
            return;
        }
        if (SecurityUtils.isCoach()) {
            Long coachId = SecurityUtils.getCurrentUserId();
            if (plan.getCoach() == null || coachId == null || !plan.getCoach().getId().equals(coachId)) {
                throw new IllegalArgumentException("无权限访问该计划动作");
            }
            return;
        }
        if (SecurityUtils.isMember()) {
            Long memberUserId = plan.getMember().getUserId();
            if (memberUserId == null || !memberUserId.equals(SecurityUtils.getCurrentUserId())) {
                throw new IllegalArgumentException("无权限访问该计划动作");
            }
            return;
        }
        throw new IllegalArgumentException("无权限访问该计划动作");
    }

    private void validateWriteAccess(TrainingPlan plan) {
        if (plan.getStatus() == PlanStatus.ARCHIVED) {
            throw new IllegalArgumentException("已归档计划不可继续编辑动作");
        }
        validateReadAccess(plan);
    }
}
