package com.gym.backend.repository;

import com.gym.backend.domain.PlanItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanItemRepository extends JpaRepository<PlanItem, Long> {
    List<PlanItem> findByPlan_Id(Long planId);
}
