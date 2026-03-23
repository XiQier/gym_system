package com.gym.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.gym.backend.domain.Measurement;
import com.gym.backend.domain.Member;
import com.gym.backend.dto.report.CompareReportResponse;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.TrainingPlanRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MeasurementRepository measurementRepository;

    @Mock
    private TrainingPlanRepository trainingPlanRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    void compareShouldAggregateTwoRanges() {
        Member member = new Member();
        member.setId(1L);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(measurementRepository.findByMember_IdAndDateBetweenOrderByDateAsc(
                1L, LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31")))
                .thenReturn(List.of(measurement(56.0, 21.0, 38.0), measurement(58.0, 23.0, 40.0)));
        when(measurementRepository.findByMember_IdAndDateBetweenOrderByDateAsc(
                1L, LocalDate.parse("2026-02-01"), LocalDate.parse("2026-02-28")))
                .thenReturn(List.of(measurement(60.0, 24.0, 39.0)));

        CompareReportResponse response = reportService.compare(
                1L,
                LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-31"),
                LocalDate.parse("2026-02-01"),
                LocalDate.parse("2026-02-28"));

        assertEquals(List.of("体重", "体脂率", "肌肉量"), response.getLabels());
        assertEquals(List.of(57.0, 22.0, 39.0), response.getSeries().get(0).getData());
        assertEquals(List.of(60.0, 24.0, 39.0), response.getSeries().get(1).getData());
    }

    @Test
    void compareShouldRejectMissingMeasurements() {
        Member member = new Member();
        member.setId(1L);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(measurementRepository.findByMember_IdAndDateBetweenOrderByDateAsc(
                1L, LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31")))
                .thenReturn(List.of());
        when(measurementRepository.findByMember_IdAndDateBetweenOrderByDateAsc(
                1L, LocalDate.parse("2026-02-01"), LocalDate.parse("2026-02-28")))
                .thenReturn(List.of(measurement(60.0, 24.0, 39.0)));

        assertThrows(IllegalArgumentException.class, () -> reportService.compare(
                1L,
                LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-31"),
                LocalDate.parse("2026-02-01"),
                LocalDate.parse("2026-02-28")));
    }

    private Measurement measurement(double weight, double bodyFat, double muscleMass) {
        Measurement measurement = new Measurement();
        measurement.setWeight(weight);
        measurement.setBodyFat(bodyFat);
        measurement.setMuscleMass(muscleMass);
        return measurement;
    }
}
