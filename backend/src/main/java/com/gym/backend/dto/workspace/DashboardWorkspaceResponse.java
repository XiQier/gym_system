package com.gym.backend.dto.workspace;

import com.gym.backend.dto.report.TrendResponse;
import java.util.List;

public record DashboardWorkspaceResponse(
        String role,
        String headline,
        String subheadline,
        List<Metric> metrics,
        List<Action> quickActions,
        List<Todo> todos,
        List<Insight> insights,
        List<MemberSpotlight> memberSpotlights,
        List<FeedItem> feed,
        TrendResponse bodyFatTrend,
        TrendResponse weightTrend,
        TrendResponse planCompletionTrend
) {
    public record Metric(
            String key,
            String label,
            String value,
            String hint,
            String delta,
            String tone
    ) {
    }

    public record Action(
            String title,
            String description,
            String to,
            String tone
    ) {
    }

    public record Todo(
            String id,
            String title,
            String description,
            String dueLabel,
            String status,
            String to
    ) {
    }

    public record Insight(
            String title,
            String value,
            String description,
            String delta,
            String tone
    ) {
    }

    public record MemberSpotlight(
            Long memberId,
            String memberName,
            String stage,
            String tag,
            String trendSummary,
            String nextAction,
            String lastMeasurementDate,
            String planStatus
    ) {
    }

    public record FeedItem(
            String title,
            String detail,
            String time,
            String type
    ) {
    }
}
