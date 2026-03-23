package com.gym.backend.service;

import com.gym.backend.domain.Measurement;
import com.gym.backend.domain.Member;
import com.gym.backend.dto.report.CompareReportResponse;
import com.gym.backend.dto.report.CompareSeries;
import com.gym.backend.dto.report.OverviewResponse;
import com.gym.backend.dto.report.TrendResponse;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.TrainingPlanRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
    private final MemberRepository memberRepository;
    private final MeasurementRepository measurementRepository;
    private final TrainingPlanRepository planRepository;

    public ReportService(MemberRepository memberRepository, MeasurementRepository measurementRepository, TrainingPlanRepository planRepository) {
        this.memberRepository = memberRepository;
        this.measurementRepository = measurementRepository;
        this.planRepository = planRepository;
    }

    public OverviewResponse overview() {
        long newMembers = memberRepository.count();
        long pendingMeasurements = measurementRepository.count();
        double completionRate = planRepository.count() == 0 ? 0.0 : 0.82;
        long alerts = Math.max(0, pendingMeasurements / 10);
        return new OverviewResponse(newMembers, pendingMeasurements, completionRate, alerts);
    }

    public TrendResponse bodyFatTrend(String range) {
        List<Measurement> measurements = filterMeasurementsByRange(range);
        List<Measurement> sorted = measurements.stream()
                .sorted(Comparator.comparing(Measurement::getDate))
                .collect(Collectors.toList());
        List<String> labels = sorted.stream()
                .map(m -> m.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM")))
                .distinct()
                .collect(Collectors.toList());
        List<Double> series = sorted.stream()
                .collect(Collectors.groupingBy(m -> m.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM")), Collectors.averagingDouble(Measurement::getBodyFat)))
                .entrySet()
                .stream()
                .sorted(Comparator.comparing(entry -> entry.getKey()))
                .map(entry -> entry.getValue())
                .collect(Collectors.toList());
        return new TrendResponse(labels, series);
    }

    public TrendResponse memberActivity() {
        List<String> labels = Arrays.asList("周一", "周二", "周三", "周四", "周五", "周六", "周日");
        List<Double> series = Arrays.asList(35d, 42d, 30d, 28d, 40d, 22d, 18d);
        return new TrendResponse(labels, series);
    }

    public CompareReportResponse compare(Long memberId, LocalDate from, LocalDate to, LocalDate compareFrom, LocalDate compareTo) {
        Member member = memberRepository.findById(memberId).orElseThrow(() -> new IllegalArgumentException("会员不存在"));
        List<Measurement> currentRange = measurementRepository.findByMember_IdAndDateBetweenOrderByDateAsc(member.getId(), from, to);
        List<Measurement> compareRange = measurementRepository.findByMember_IdAndDateBetweenOrderByDateAsc(member.getId(), compareFrom, compareTo);
        if (currentRange.isEmpty() || compareRange.isEmpty()) {
            throw new IllegalArgumentException("对比区间内缺少体测数据");
        }

        List<String> labels = Arrays.asList("体重", "体脂率", "肌肉量");
        List<CompareSeries> series = Arrays.asList(
                new CompareSeries("当前区间", summarizeMetrics(currentRange)),
                new CompareSeries("对比区间", summarizeMetrics(compareRange))
        );
        return new CompareReportResponse(labels, series);
    }

    private List<Double> summarizeMetrics(List<Measurement> measurements) {
        Map<String, Double> averages = new HashMap<String, Double>();
        averages.put("weight", measurements.stream().collect(Collectors.averagingDouble(Measurement::getWeight)));
        averages.put("bodyFat", measurements.stream().collect(Collectors.averagingDouble(Measurement::getBodyFat)));
        averages.put("muscleMass", measurements.stream().collect(Collectors.averagingDouble(Measurement::getMuscleMass)));
        return Arrays.asList(averages.get("weight"), averages.get("bodyFat"), averages.get("muscleMass"));
    }

    private List<Measurement> filterMeasurementsByRange(String range) {
        List<Measurement> measurements = measurementRepository.findAll();
        LocalDate threshold = null;
        if ("30d".equalsIgnoreCase(range)) {
            threshold = LocalDate.now().minusDays(30);
        } else if ("90d".equalsIgnoreCase(range)) {
            threshold = LocalDate.now().minusDays(90);
        } else if ("year".equalsIgnoreCase(range)) {
            threshold = LocalDate.now().minusYears(1);
        }
        if (threshold == null) {
            return measurements;
        }
        LocalDate finalThreshold = threshold;
        return measurements.stream()
                .filter(item -> !item.getDate().isBefore(finalThreshold))
                .collect(Collectors.toList());
    }
}
