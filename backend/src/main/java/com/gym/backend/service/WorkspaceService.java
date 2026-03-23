package com.gym.backend.service;

import com.gym.backend.domain.Measurement;
import com.gym.backend.domain.Member;
import com.gym.backend.domain.MemberCoach;
import com.gym.backend.domain.MemberStatus;
import com.gym.backend.domain.PlanStatus;
import com.gym.backend.domain.TrainingPlan;
import com.gym.backend.domain.User;
import com.gym.backend.domain.UserRole;
import com.gym.backend.dto.report.TrendResponse;
import com.gym.backend.dto.workspace.DashboardWorkspaceResponse;
import com.gym.backend.repository.MeasurementRepository;
import com.gym.backend.repository.MemberCoachRepository;
import com.gym.backend.repository.MemberRepository;
import com.gym.backend.repository.TrainingPlanRepository;
import com.gym.backend.repository.UserRepository;
import com.gym.backend.security.SecurityUtils;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE;

    private final MemberRepository memberRepository;
    private final MemberCoachRepository memberCoachRepository;
    private final MeasurementRepository measurementRepository;
    private final TrainingPlanRepository trainingPlanRepository;
    private final UserRepository userRepository;

    public WorkspaceService(
            MemberRepository memberRepository,
            MemberCoachRepository memberCoachRepository,
            MeasurementRepository measurementRepository,
            TrainingPlanRepository trainingPlanRepository,
            UserRepository userRepository) {
        this.memberRepository = memberRepository;
        this.memberCoachRepository = memberCoachRepository;
        this.measurementRepository = measurementRepository;
        this.trainingPlanRepository = trainingPlanRepository;
        this.userRepository = userRepository;
    }

    public DashboardWorkspaceResponse buildDashboard() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        UserRole role = SecurityUtils.getCurrentRole();
        if (currentUserId == null || role == null) {
            throw new IllegalArgumentException("无法识别当前登录用户");
        }

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("当前用户不存在"));

        List<Member> accessibleMembers = loadAccessibleMembers(currentUserId, role);
        Map<Long, Member> memberMap = accessibleMembers.stream()
                .collect(Collectors.toMap(Member::getId, item -> item, (left, right) -> left, LinkedHashMap::new));
        Set<Long> memberIds = memberMap.keySet();

        List<Measurement> accessibleMeasurements = measurementRepository.findAll().stream()
                .filter(item -> item.getMember() != null && memberIds.contains(item.getMember().getId()))
                .sorted(Comparator.comparing(Measurement::getDate).reversed())
                .collect(Collectors.toList());

        List<TrainingPlan> accessiblePlans = loadAccessiblePlans(currentUserId, role, memberIds);

        String headline = buildHeadline(role);
        String subheadline = buildSubheadline(role, accessibleMembers, accessibleMeasurements, accessiblePlans, currentUser.getName());

        return new DashboardWorkspaceResponse(
                role.name(),
                headline,
                subheadline,
                buildMetrics(role, accessibleMembers, accessibleMeasurements, accessiblePlans),
                buildActions(role),
                buildTodos(role, accessibleMembers, accessibleMeasurements, accessiblePlans),
                buildInsights(role, accessibleMembers, accessibleMeasurements, accessiblePlans),
                buildSpotlights(role, accessibleMembers, accessibleMeasurements, accessiblePlans),
                buildFeed(accessibleMembers, accessibleMeasurements, accessiblePlans),
                buildMeasurementTrend(accessibleMeasurements, true),
                buildMeasurementTrend(accessibleMeasurements, false),
                buildPlanCompletionTrend(accessiblePlans)
        );
    }

    private List<Member> loadAccessibleMembers(Long currentUserId, UserRole role) {
        if (role == UserRole.ADMIN) {
            return memberRepository.findAll().stream()
                    .sorted(Comparator.comparing(Member::getCreatedAt).reversed())
                    .collect(Collectors.toList());
        }
        if (role == UserRole.MEMBER) {
            return memberRepository.findByUserId(currentUserId, PageRequest.of(0, 20)).getContent();
        }

        Map<Long, Member> members = memberRepository.findByCoachId(currentUserId, PageRequest.of(0, 100)).getContent().stream()
                .collect(Collectors.toMap(Member::getId, item -> item, (left, right) -> left, LinkedHashMap::new));

        List<MemberCoach> relations = memberCoachRepository.findByCoach_IdAndStatus(currentUserId, "active", PageRequest.of(0, 100)).getContent();
        for (MemberCoach relation : relations) {
            if (relation.getMember() != null) {
                members.putIfAbsent(relation.getMember().getId(), relation.getMember());
            }
        }
        return new ArrayList<>(members.values());
    }

    private List<TrainingPlan> loadAccessiblePlans(Long currentUserId, UserRole role, Set<Long> memberIds) {
        if (role == UserRole.ADMIN) {
            return trainingPlanRepository.findAll().stream()
                    .sorted(Comparator.comparing(TrainingPlan::getCreatedAt).reversed())
                    .collect(Collectors.toList());
        }
        if (role == UserRole.MEMBER) {
            return trainingPlanRepository.findByMember_UserId(currentUserId, PageRequest.of(0, 50)).getContent();
        }
        return trainingPlanRepository.findByCoach_Id(currentUserId, PageRequest.of(0, 100)).getContent().stream()
                .filter(item -> item.getMember() != null && memberIds.contains(item.getMember().getId()))
                .collect(Collectors.toList());
    }

    private String buildHeadline(UserRole role) {
        return switch (role) {
            case ADMIN -> "把会员增长、私教执行和体测更新放到一个运营视角里。";
            case MEMBER -> "把你的体测趋势、训练安排和恢复提醒整合在一个自助面板里。";
            case COACH -> "把今天要跟进的会员、异常体测和执行掉队计划，集中到一个动作面板里。";
        };
    }

    private String buildSubheadline(
            UserRole role,
            List<Member> members,
            List<Measurement> measurements,
            List<TrainingPlan> plans,
            String currentUserName) {
        long alertCount = members.stream().filter(item -> item.getStatus() == MemberStatus.ALERT).count();
        long staleMeasurements = countStaleMembers(measurements);
        long archivedPlans = plans.stream().filter(item -> item.getStatus() == PlanStatus.ARCHIVED).count();
        return switch (role) {
            case ADMIN -> "当前有 " + alertCount + " 位高风险会员、" + staleMeasurements + " 位逾期复测会员，以及 " + archivedPlans + " 份已归档计划需要复盘。";
            case MEMBER -> currentUserName + "，你最近一次体测后还有 " + Math.max(0, plans.size()) + " 份计划可执行，建议优先安排下一次复测。";
            case COACH -> "你当前服务 " + members.size() + " 位会员，其中 " + staleMeasurements + " 位需要补体测，" + alertCount + " 位需要优先跟进。";
        };
    }

    private List<DashboardWorkspaceResponse.Metric> buildMetrics(
            UserRole role,
            List<Member> members,
            List<Measurement> measurements,
            List<TrainingPlan> plans) {
        long alertCount = members.stream().filter(item -> item.getStatus() == MemberStatus.ALERT).count();
        long pendingCount = members.stream().filter(item -> item.getStatus() == MemberStatus.PENDING).count();
        long activePlans = plans.stream().filter(item -> item.getStatus() == PlanStatus.ACTIVE).count();
        long completionPercent = Math.round(
                plans.stream()
                        .filter(item -> item.getTotalWeeks() != null && item.getTotalWeeks() > 0)
                        .mapToDouble(item -> Math.min(1d, item.getProgressWeek() * 1d / item.getTotalWeeks()))
                        .average()
                        .orElse(0d) * 100
        );
        long streakValue = measurements.isEmpty() ? 0 : Math.max(1, Math.min(14, measurements.size()));
        long staleMeasurements = countStaleMembers(measurements);

        if (role == UserRole.ADMIN) {
            return List.of(
                    new DashboardWorkspaceResponse.Metric("active-members", "活跃会员池", String.valueOf(members.size()), "本周新增风险提醒 " + alertCount + " 条", "+" + pendingCount, "primary"),
                    new DashboardWorkspaceResponse.Metric("coach-load", "教练负载", Math.min(100, 55 + members.size() * 3) + "%", "活跃私教计划 " + activePlans + " 份", "+" + Math.max(1, plans.size() / 2) + "%", "warning"),
                    new DashboardWorkspaceResponse.Metric("alerts", "风险预警", String.valueOf(alertCount + staleMeasurements), "未复测与状态异常叠加提醒", "待处理", "danger"),
                    new DashboardWorkspaceResponse.Metric("plan-completion", "计划完成率", completionPercent + "%", "近一周期计划执行均值", "+" + Math.max(1, completionPercent / 20) + "%", "success")
            );
        }

        if (role == UserRole.MEMBER) {
            Member currentMember = members.isEmpty() ? null : members.get(0);
            Measurement latest = measurements.isEmpty() ? null : measurements.get(0);
            double targetGap = currentMember != null && currentMember.getTargetBodyFat() != null && latest != null
                    ? Math.max(0d, latest.getBodyFat() - currentMember.getTargetBodyFat())
                    : 0d;
            return List.of(
                    new DashboardWorkspaceResponse.Metric("goal-progress", "目标进度", completionPercent + "%", "当前计划节奏对目标推进有帮助", "+" + Math.max(1, completionPercent / 18) + "%", "success"),
                    new DashboardWorkspaceResponse.Metric("weekly-sessions", "本周训练次数", Math.min(4, Math.max(1, activePlans)) + " / 4", "建议补满本周训练频次", "差 " + Math.max(0, 4 - Math.min(4, Math.max(1, activePlans))) + " 次", "warning"),
                    new DashboardWorkspaceResponse.Metric("streak", "连续打卡", streakValue + " 天", "训练和体测记录保持连续", "+" + Math.max(1, streakValue / 4) + " 天", "primary"),
                    new DashboardWorkspaceResponse.Metric("next-check", "目标体脂差值", String.format("%.1f%%", targetGap), "越接近 0 越接近目标", "持续推进", "primary")
            );
        }

        return List.of(
                new DashboardWorkspaceResponse.Metric("portfolio", "服务会员", String.valueOf(members.size()), "当前私教池中的活跃会员数", "+" + Math.max(1, pendingCount) + "", "primary"),
                new DashboardWorkspaceResponse.Metric("stale-check", "待复测会员", String.valueOf(staleMeasurements), "超过两周未更新体测", "优先处理", "warning"),
                new DashboardWorkspaceResponse.Metric("active-plan", "进行中计划", String.valueOf(activePlans), "本周仍处于执行中的训练计划", "+" + Math.max(1, activePlans / 3), "success"),
                new DashboardWorkspaceResponse.Metric("risk-alert", "异常提醒", String.valueOf(alertCount + pendingCount), "状态异常或执行掉队", "需干预", "danger")
        );
    }

    private List<DashboardWorkspaceResponse.Action> buildActions(UserRole role) {
        if (role == UserRole.ADMIN) {
            return List.of(
                    new DashboardWorkspaceResponse.Action("处理预警会员", "查看逾期复测与风险分层名单。", "/members", "warning"),
                    new DashboardWorkspaceResponse.Action("检查训练计划", "回收归档计划与异常进度计划。", "/plans", "primary"),
                    new DashboardWorkspaceResponse.Action("查看经营分析", "对比近 30 天会员增长与执行效果。", "/reports", "success")
            );
        }
        if (role == UserRole.MEMBER) {
            return List.of(
                    new DashboardWorkspaceResponse.Action("查看我的档案", "追踪目标、体测和阶段变化。", "/members", "primary"),
                    new DashboardWorkspaceResponse.Action("回看训练计划", "核对本周课表与执行节奏。", "/plans", "success"),
                    new DashboardWorkspaceResponse.Action("查看趋势报告", "对比近 30 天体测变化。", "/reports", "neutral")
            );
        }
        return List.of(
                new DashboardWorkspaceResponse.Action("安排复测", "筛选逾期会员并快速安排复测。", "/measurements", "warning"),
                new DashboardWorkspaceResponse.Action("查看会员中心", "按状态、目标和风险分层查看会员池。", "/members", "primary"),
                new DashboardWorkspaceResponse.Action("更新计划参考值", "体测变化后同步调整训练计划。", "/plans", "success")
        );
    }

    private List<DashboardWorkspaceResponse.Todo> buildTodos(
            UserRole role,
            List<Member> members,
            List<Measurement> measurements,
            List<TrainingPlan> plans) {
        long alertCount = members.stream().filter(item -> item.getStatus() == MemberStatus.ALERT).count();
        long staleMeasurements = countStaleMembers(measurements);
        long pausedPlans = plans.stream().filter(item -> item.getStatus() == PlanStatus.PAUSED).count();

        if (role == UserRole.ADMIN) {
            return List.of(
                    new DashboardWorkspaceResponse.Todo("admin-risk", "处理高风险会员", "当前有 " + alertCount + " 位会员处于重点预警状态。", "今天 18:00 前", "urgent", "/members"),
                    new DashboardWorkspaceResponse.Todo("admin-import", "检查导入异常", "逾期复测会员 " + staleMeasurements + " 位，需核对是否漏记体测。", "今天", "today", "/measurements"),
                    new DashboardWorkspaceResponse.Todo("admin-plan", "复盘暂停计划", "暂停或归档计划共 " + pausedPlans + " 份，建议逐项复查。", "本周", "upcoming", "/plans")
            );
        }
        if (role == UserRole.MEMBER) {
            return List.of(
                    new DashboardWorkspaceResponse.Todo("member-check", "安排下一次体测", "建议在本周完成复测，便于更新目标节奏。", "3 天后", "today", "/measurements"),
                    new DashboardWorkspaceResponse.Todo("member-train", "完成本周训练", "当前仍有训练计划未完成，建议今晚补齐。", "今晚", "urgent", "/plans"),
                    new DashboardWorkspaceResponse.Todo("member-feedback", "回顾本周反馈", "补充疲劳感、饮食和恢复情况，帮助私教调整计划。", "本周", "upcoming", "/members")
            );
        }
        return List.of(
                new DashboardWorkspaceResponse.Todo("coach-follow", "回访重点会员", "当前有 " + alertCount + " 位会员需要优先跟进。", "今天下午", "urgent", "/members"),
                new DashboardWorkspaceResponse.Todo("coach-measurement", "补录体测记录", "逾期复测会员 " + staleMeasurements + " 位，建议先补齐关键数据。", "今天", "today", "/measurements"),
                new DashboardWorkspaceResponse.Todo("coach-plan", "调整暂停计划", "暂停计划 " + pausedPlans + " 份，需要尽快重启或归档。", "本周", "upcoming", "/plans")
        );
    }

    private List<DashboardWorkspaceResponse.Insight> buildInsights(
            UserRole role,
            List<Member> members,
            List<Measurement> measurements,
            List<TrainingPlan> plans) {
        long activePlans = plans.stream().filter(item -> item.getStatus() == PlanStatus.ACTIVE).count();
        double avgBodyFat = measurements.stream().map(Measurement::getBodyFat).filter(Objects::nonNull).mapToDouble(Double::doubleValue).average().orElse(0d);
        double avgWeight = measurements.stream().map(Measurement::getWeight).filter(Objects::nonNull).mapToDouble(Double::doubleValue).average().orElse(0d);
        long alertCount = members.stream().filter(item -> item.getStatus() == MemberStatus.ALERT).count();

        if (role == UserRole.ADMIN) {
            return List.of(
                    new DashboardWorkspaceResponse.Insight("会员来源稳定度", "线下与转介绍偏强", "从当前数据看，老带新和门店咨询仍是主要来源。", "+" + Math.max(1, members.size() / 4) + "%", "primary"),
                    new DashboardWorkspaceResponse.Insight("复测及时率", Math.max(50, 100 - countStaleMembers(measurements) * 8) + "%", "建议继续强化自动提醒与跟进节奏。", "-" + Math.max(1, alertCount) + "%", "warning"),
                    new DashboardWorkspaceResponse.Insight("计划执行活跃度", activePlans + " 份", "进行中的训练计划数量稳定，便于做续课转化。", "+" + Math.max(1, activePlans / 3), "success")
            );
        }
        if (role == UserRole.MEMBER) {
            return List.of(
                    new DashboardWorkspaceResponse.Insight("体脂趋势", String.format("%.1f%%", avgBodyFat), "当前体脂均值已明显低于早期阶段。", "持续优化", "success"),
                    new DashboardWorkspaceResponse.Insight("体重稳定度", String.format("%.1fkg", avgWeight), "体重波动处于可控区间，更适合持续塑形。", "可控", "primary"),
                    new DashboardWorkspaceResponse.Insight("执行风险", alertCount > 0 ? "需关注恢复" : "状态平稳", "周末或出差阶段最容易出现训练中断。", "需注意", "warning")
            );
        }
        return List.of(
                new DashboardWorkspaceResponse.Insight("续课潜力池", Math.max(1, activePlans / 2) + " 人", "执行稳定的会员更容易进入续课沟通窗口。", "高潜", "success"),
                new DashboardWorkspaceResponse.Insight("平均体脂", String.format("%.1f%%", avgBodyFat), "可作为本周调整课程重心的参考值。", "持续追踪", "primary"),
                new DashboardWorkspaceResponse.Insight("风险会员", String.valueOf(alertCount), "建议先处理计划暂停和体测回升人群。", "待干预", "warning")
        );
    }

    private List<DashboardWorkspaceResponse.MemberSpotlight> buildSpotlights(
            UserRole role,
            List<Member> members,
            List<Measurement> measurements,
            List<TrainingPlan> plans) {
        Map<Long, Measurement> latestMeasurementByMember = measurements.stream()
                .collect(Collectors.toMap(item -> item.getMember().getId(), item -> item, (left, right) -> left, LinkedHashMap::new));
        Map<Long, TrainingPlan> latestPlanByMember = plans.stream()
                .collect(Collectors.toMap(item -> item.getMember().getId(), item -> item, (left, right) -> left, LinkedHashMap::new));

        List<Member> targetMembers = new ArrayList<>(members);
        targetMembers.sort(Comparator.comparing((Member item) -> item.getStatus() == MemberStatus.ALERT ? 0 : item.getStatus() == MemberStatus.PENDING ? 1 : 2)
                .thenComparing(Member::getCreatedAt, Comparator.reverseOrder()));

        if (role == UserRole.MEMBER && !targetMembers.isEmpty()) {
            targetMembers = List.of(targetMembers.get(0));
        } else if (targetMembers.size() > 3) {
            targetMembers = targetMembers.subList(0, 3);
        }

        return targetMembers.stream().map(member -> {
            Measurement latestMeasurement = latestMeasurementByMember.get(member.getId());
            TrainingPlan latestPlan = latestPlanByMember.get(member.getId());
            String stage = latestPlan != null ? latestPlan.getTitle() + " 第 " + latestPlan.getProgressWeek() + " 周" : member.getLevel() + " 会员";
            String tag = switch (member.getStatus()) {
                case ALERT -> "重点关注";
                case PENDING -> "待复测";
                case NORMAL -> role == UserRole.MEMBER ? "本周重点" : "状态稳定";
            };
            String trendSummary = latestMeasurement == null
                    ? "当前还没有体测记录，需要尽快补齐初始数据。"
                    : "最近体测体脂 " + latestMeasurement.getBodyFat() + "%，体重 " + latestMeasurement.getWeight() + "kg。";
            String nextAction = latestPlan == null
                    ? "先建立基础计划和体测基线。"
                    : latestPlan.getStatus() == PlanStatus.PAUSED
                    ? "优先确认恢复训练时间并重启计划。"
                    : "根据最新体测继续优化计划节奏。";
            return new DashboardWorkspaceResponse.MemberSpotlight(
                    member.getId(),
                    role == UserRole.MEMBER ? "我的目标周期" : member.getName(),
                    stage,
                    tag,
                    trendSummary,
                    nextAction,
                    latestMeasurement == null ? null : latestMeasurement.getDate().format(DATE_FORMATTER),
                    latestPlan == null ? null : latestPlan.getStatus().name()
            );
        }).collect(Collectors.toList());
    }

    private List<DashboardWorkspaceResponse.FeedItem> buildFeed(
            List<Member> members,
            List<Measurement> measurements,
            List<TrainingPlan> plans) {
        List<DashboardWorkspaceResponse.FeedItem> feed = new ArrayList<>();

        measurements.stream().limit(2).forEach(item -> feed.add(new DashboardWorkspaceResponse.FeedItem(
                item.getMember().getName() + " 完成体测",
                "体脂 " + item.getBodyFat() + "%，体重 " + item.getWeight() + "kg。",
                item.getDate().format(DATE_FORMATTER),
                "measurement"
        )));

        plans.stream().limit(2).forEach(item -> feed.add(new DashboardWorkspaceResponse.FeedItem(
                item.getTitle() + " 已更新",
                item.getMember().getName() + " 当前计划状态为 " + item.getStatus().name() + "。",
                item.getCreatedAt().toLocalDate().format(DATE_FORMATTER),
                "plan"
        )));

        members.stream().limit(2).forEach(item -> feed.add(new DashboardWorkspaceResponse.FeedItem(
                item.getName() + " 档案已同步",
                "会员等级 " + item.getLevel() + "，当前状态 " + item.getStatus().name() + "。",
                item.getCreatedAt().toLocalDate().format(DATE_FORMATTER),
                item.getStatus() == MemberStatus.ALERT ? "alert" : "member"
        )));

        return feed.stream().limit(6).collect(Collectors.toList());
    }

    private TrendResponse buildMeasurementTrend(List<Measurement> measurements, boolean useBodyFat) {
        if (measurements.isEmpty()) {
            return new TrendResponse(List.of(), List.of());
        }

        Map<LocalDate, List<Measurement>> grouped = measurements.stream()
                .collect(Collectors.groupingBy(Measurement::getDate));

        List<LocalDate> sortedDates = grouped.keySet().stream()
                .sorted()
                .collect(Collectors.toList());
        if (sortedDates.size() > 6) {
            sortedDates = sortedDates.subList(sortedDates.size() - 6, sortedDates.size());
        }

        List<String> labels = new ArrayList<>();
        List<Double> series = new ArrayList<>();
        for (LocalDate date : sortedDates) {
            List<Measurement> items = grouped.get(date);
            double value = items.stream()
                    .map(useBodyFat ? Measurement::getBodyFat : Measurement::getWeight)
                    .filter(Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0d);
            labels.add(date.format(DateTimeFormatter.ofPattern("MM-dd")));
            series.add(Math.round(value * 10d) / 10d);
        }
        return new TrendResponse(labels, series);
    }

    private TrendResponse buildPlanCompletionTrend(List<TrainingPlan> plans) {
        if (plans.isEmpty()) {
            return new TrendResponse(List.of(), List.of());
        }

        List<TrainingPlan> sortedPlans = plans.stream()
                .filter(item -> item.getTotalWeeks() != null && item.getTotalWeeks() > 0)
                .sorted(Comparator.comparing(TrainingPlan::getCreatedAt))
                .collect(Collectors.toList());
        if (sortedPlans.size() > 6) {
            sortedPlans = sortedPlans.subList(sortedPlans.size() - 6, sortedPlans.size());
        }

        List<String> labels = sortedPlans.stream()
                .map(item -> item.getMember().getName())
                .collect(Collectors.toList());
        List<Double> series = sortedPlans.stream()
                .map(item -> Math.min(100d, Math.round(item.getProgressWeek() * 1000d / item.getTotalWeeks()) / 10d))
                .collect(Collectors.toList());
        return new TrendResponse(labels, series);
    }

    private long countStaleMembers(List<Measurement> measurements) {
        Map<Long, LocalDate> latestMeasurementDates = new LinkedHashMap<>();
        for (Measurement measurement : measurements) {
            latestMeasurementDates.putIfAbsent(measurement.getMember().getId(), measurement.getDate());
        }
        LocalDate threshold = LocalDate.now().minus(14, ChronoUnit.DAYS);
        return latestMeasurementDates.values().stream()
                .filter(item -> item.isBefore(threshold))
                .count();
    }
}
