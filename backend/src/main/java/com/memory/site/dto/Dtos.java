package com.memory.site.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record UserView(
            Long id,
            String username,
            String displayName,
            String role,
            String contact
    ) {}

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 32)
            @Pattern(regexp = "[\\p{L}\\p{N}_-]+", message = "用户名只能包含文字、数字、下划线和短横线")
            String username,
            @NotBlank @Size(min = 3, max = 72) String password,
            @NotBlank @Size(max = 60) String displayName,
            @NotBlank String role,
            @Size(max = 120) String contact
    ) {}

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            String token,
            UserView user
    ) {}

    public record ActivityRequest(
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 480) String summary,
            @NotBlank String description,
            @NotBlank @Size(max = 180) String location,
            @Size(max = 40) String theme,
            @NotNull LocalDateTime startAt,
            @NotNull LocalDateTime endAt
    ) {}

    public record ApplyRequest(
            @Size(max = 480) String note
    ) {}

    public record ReviewDecision(
            @NotBlank String decision,
            @Size(max = 480) String note
    ) {}

    public record ActivityView(
            Long id,
            String title,
            String summary,
            String description,
            String location,
            String theme,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String status,
            String adminNote,
            Long organizerId,
            String organizerName,
            LocalDateTime createdAt,
            long participantCount,
            long approvedSubmissionCount,
            long pendingApplicationCount,
            long pendingSubmissionCount,
            boolean activeNow
    ) {}

    public record ApplicationView(
            Long id,
            Long activityId,
            String activityTitle,
            Long volunteerId,
            String volunteerName,
            String volunteerUsername,
            String note,
            String status,
            String organizerNote,
            LocalDateTime createdAt,
            LocalDateTime reviewedAt
    ) {}

    public record SubmissionView(
            Long id,
            Long activityId,
            String activityTitle,
            Long volunteerId,
            String volunteerName,
            String comment,
            String imageUrl,
            String originalFilename,
            String status,
            String organizerNote,
            LocalDateTime createdAt,
            LocalDateTime reviewedAt
    ) {}

    public record ActivityDetailView(
            ActivityView activity,
            List<SubmissionView> submissions
    ) {}

    public record HealthView(
            String status,
            LocalDateTime time
    ) {}
}
