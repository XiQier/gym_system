package com.gym.backend.repository;

import com.gym.backend.domain.PlanStatus;
import com.gym.backend.domain.TrainingPlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingPlanRepository extends JpaRepository<TrainingPlan, Long> {
    Page<TrainingPlan> findByStatus(PlanStatus status, Pageable pageable);
    Page<TrainingPlan> findByCoach_Id(Long coachId, Pageable pageable);
    Page<TrainingPlan> findByCoach_IdAndStatus(Long coachId, PlanStatus status, Pageable pageable);
    Page<TrainingPlan> findByMember_UserId(Long userId, Pageable pageable);
    Page<TrainingPlan> findByMember_UserIdAndStatus(Long userId, PlanStatus status, Pageable pageable);
    Optional<TrainingPlan> findById(Long id);
    boolean existsByMember_IdAndCoach_Id(Long memberId, Long coachId);
    List<TrainingPlan> findByMember_Id(Long memberId);
    List<TrainingPlan> findByMember_IdAndStatus(Long memberId, PlanStatus status);
}
