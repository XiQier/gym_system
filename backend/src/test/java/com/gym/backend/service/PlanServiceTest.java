package com.gym.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gym.backend.domain.Measurement;
import com.gym.backend.domain.Member;
import com.gym.backend.domain.TrainingPlan;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.PlanItemRepository;
import com.gym.backend.repository.TrainingPlanRepository;
import com.gym.backend.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock
    private TrainingPlanRepository trainingPlanRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PlanItemRepository planItemRepository;

    @Mock
    private MeasurementRepository measurementRepository;

    @InjectMocks
    private PlanService planService;

    @Test
    void syncPlanReferencesShouldUseLatestMeasurement() {
        TrainingPlan plan = new TrainingPlan();
        Member member = new Member();
        member.setId(1L);
        plan.setMember(member);

        Measurement latest = new Measurement();
        latest.setDate(LocalDate.parse("2026-03-19"));
        latest.setWeight(55.8);
        latest.setBodyFat(20.4);
        latest.setMuscleMass(39.3);

        when(trainingPlanRepository.findByMember_Id(1L)).thenReturn(List.of(plan));
        when(measurementRepository.findTopByMember_IdOrderByDateDescIdDesc(1L)).thenReturn(Optional.of(latest));

        planService.syncPlanReferencesForMember(1L);

        assertEquals(LocalDate.parse("2026-03-19"), plan.getReferenceMeasurementDate());
        assertEquals(55.8, plan.getReferenceWeight());
        assertEquals(20.4, plan.getReferenceBodyFat());
        assertEquals(39.3, plan.getReferenceMuscleMass());
        verify(trainingPlanRepository).saveAll(List.of(plan));
    }
}
