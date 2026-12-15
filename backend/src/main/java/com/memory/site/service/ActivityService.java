package com.memory.site.service;

import com.memory.site.config.ApiException;
import com.memory.site.domain.Enums.ActivityStatus;
import com.memory.site.domain.Enums.ReviewStatus;
import com.memory.site.dto.Dtos.ActivityDetailView;
import com.memory.site.dto.Dtos.ActivityRequest;
import com.memory.site.dto.Dtos.ActivityView;
import com.memory.site.dto.Dtos.ApplicationView;
import com.memory.site.dto.Dtos.ApplyRequest;
import com.memory.site.dto.Dtos.ReviewDecision;
import com.memory.site.dto.Dtos.SubmissionView;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class ActivityService {
    private static final Set<String> THEMES = Set.of("MEMORY", "ARCHIVE", "ORAL_HISTORY", "TOUR", "EDUCATION");
    private static final String ACTIVITY_SELECT = """
            SELECT a.id, a.title, a.summary, a.description, a.location, a.theme,
                   a.start_at, a.end_at, a.status, a.admin_note, a.organizer_id,
                   u.display_name AS organizer_name, a.created_at,
                   (SELECT COUNT(*) FROM activity_applications ap
                    WHERE ap.activity_id = a.id AND ap.status = 'APPROVED') AS participant_count,
                   (SELECT COUNT(*) FROM activity_submissions s
                    WHERE s.activity_id = a.id AND s.status = 'APPROVED') AS approved_submission_count,
                   (SELECT COUNT(*) FROM activity_applications ap
                    WHERE ap.activity_id = a.id AND ap.status = 'PENDING_ORGANIZER') AS pending_application_count,
                   (SELECT COUNT(*) FROM activity_submissions s
                    WHERE s.activity_id = a.id AND s.status = 'PENDING_ORGANIZER') AS pending_submission_count
            FROM volunteer_activities a
            JOIN users u ON u.id = a.organizer_id
            """;

    private final JdbcClient jdbc;
    private final FileStorageService files;

    public ActivityService(JdbcClient jdbc, FileStorageService files) {
        this.jdbc = jdbc;
        this.files = files;
    }

    public List<ActivityView> listPublicActivities(String keyword, String theme) {
        StringBuilder sql = new StringBuilder(ACTIVITY_SELECT).append(" WHERE a.status = 'APPROVED'");
        Map<String, Object> params = new LinkedHashMap<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("""
                     AND (
                       a.title LIKE :keyword OR a.summary LIKE :keyword
                       OR a.description LIKE :keyword OR a.location LIKE :keyword
                     )
                    """);
            params.put("keyword", "%" + keyword.trim() + "%");
        }
        if (theme != null && !theme.isBlank()) {
            sql.append(" AND a.theme = :theme");
            params.put("theme", theme.trim().toUpperCase(Locale.ROOT));
        }
        sql.append(" ORDER BY CASE WHEN a.start_at <= :now AND a.end_at >= :now THEN 0 ELSE 1 END, a.start_at ASC");
        params.put("now", LocalDateTime.now());
        JdbcClient.StatementSpec spec = jdbc.sql(sql.toString());
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            spec = spec.param(entry.getKey(), entry.getValue());
        }
        return spec.query((rs, rowNum) -> mapActivity(rs, false, LocalDateTime.now())).list();
    }

    public ActivityDetailView getPublicActivityDetail(Long activityId) {
        LocalDateTime now = LocalDateTime.now();
        ActivityView activity = jdbc.sql(ACTIVITY_SELECT + " WHERE a.id = :id AND a.status = 'APPROVED'")
                .param("id", activityId)
                .query((rs, rowNum) -> mapActivity(rs, false, now))
                .optional()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "活动不存在或尚未通过管理员审核"));
        List<SubmissionView> submissions = jdbc.sql("""
                SELECT s.id, s.activity_id, a.title AS activity_title, s.volunteer_id,
                       u.display_name AS volunteer_name, s.comment_text, s.image_path,
                       s.original_filename, s.status, s.organizer_note, s.created_at, s.reviewed_at
                FROM activity_submissions s
                JOIN volunteer_activities a ON a.id = s.activity_id
                JOIN users u ON u.id = s.volunteer_id
                WHERE s.activity_id = :activityId AND s.status = 'APPROVED'
                ORDER BY s.created_at DESC
                """)
                .param("activityId", activityId)
                .query((rs, rowNum) -> mapSubmission(rs))
                .list();
        return new ActivityDetailView(activity, submissions);
    }

    @Transactional
    public ActivityView createActivity(Long organizerId, ActivityRequest request) {
        LocalDateTime now = LocalDateTime.now();
        if (!request.endAt().isAfter(request.startAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "活动结束时间必须晚于开始时间");
        }
        if (request.startAt().isBefore(now.minusMinutes(5))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "新申请的活动开始时间不能早于当前时间");
        }
        String theme = normalizeTheme(request.theme());
        jdbc.sql("""
                INSERT INTO volunteer_activities(
                    title, summary, description, location, theme, start_at, end_at,
                    organizer_id, status, created_at
                ) VALUES (
                    :title, :summary, :description, :location, :theme, :startAt, :endAt,
                    :organizerId, 'PENDING_ADMIN', :createdAt
                )
                """)
                .param("title", request.title().trim())
                .param("summary", request.summary().trim())
                .param("description", request.description().trim())
                .param("location", request.location().trim())
                .param("theme", theme)
                .param("startAt", request.startAt())
                .param("endAt", request.endAt())
                .param("organizerId", organizerId)
                .param("createdAt", now)
                .update();
        Long id = jdbc.sql("""
                SELECT id FROM volunteer_activities
                WHERE organizer_id = :organizerId
                ORDER BY id DESC LIMIT 1
                """)
                .param("organizerId", organizerId)
                .query(Long.class)
                .single();
        return getOrganizerActivity(id, organizerId);
    }

    public List<ActivityView> listOrganizerActivities(Long organizerId) {
        LocalDateTime now = LocalDateTime.now();
        return jdbc.sql(ACTIVITY_SELECT + """
                 WHERE a.organizer_id = :organizerId
                 ORDER BY a.created_at DESC, a.id DESC
                """)
                .param("organizerId", organizerId)
                .query((rs, rowNum) -> mapActivity(rs, true, now))
                .list();
    }

    public ActivityView getOrganizerActivity(Long activityId, Long organizerId) {
        LocalDateTime now = LocalDateTime.now();
        ActivityView activity = jdbc.sql(ACTIVITY_SELECT + " WHERE a.id = :id")
                .param("id", activityId)
                .query((rs, rowNum) -> mapActivity(rs, true, now))
                .optional()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "活动不存在"));
        if (!activity.organizerId().equals(organizerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只能管理自己申请的活动");
        }
        return activity;
    }

    public List<ApplicationView> listApplicationsForOrganizer(Long activityId, Long organizerId) {
        getOrganizerActivity(activityId, organizerId);
        return jdbc.sql("""
                SELECT ap.id, ap.activity_id, a.title AS activity_title, ap.volunteer_id,
                       u.display_name AS volunteer_name, u.username AS volunteer_username,
                       ap.note, ap.status, ap.organizer_note, ap.created_at, ap.reviewed_at
                FROM activity_applications ap
                JOIN volunteer_activities a ON a.id = ap.activity_id
                JOIN users u ON u.id = ap.volunteer_id
                WHERE ap.activity_id = :activityId
                ORDER BY CASE ap.status WHEN 'PENDING_ORGANIZER' THEN 0 ELSE 1 END, ap.created_at DESC
                """)
                .param("activityId", activityId)
                .query((rs, rowNum) -> mapApplication(rs))
                .list();
    }

    @Transactional
    public ApplicationView reviewApplication(Long applicationId, Long organizerId, ReviewDecision request) {
        String decision = decision(request.decision());
        ApplicationRow application = findApplicationRow(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "报名申请不存在"));
        getOrganizerActivity(application.activityId(), organizerId);
        jdbc.sql("""
                UPDATE activity_applications
                SET status = :status, organizer_note = :note, reviewed_at = :reviewedAt
                WHERE id = :id
                """)
                .param("status", decision)
                .param("note", clean(request.note()))
                .param("reviewedAt", LocalDateTime.now())
                .param("id", applicationId)
                .update();
        return findApplicationView(applicationId);
    }

    @Transactional
    public ApplicationView applyToActivity(Long activityId, Long volunteerId, ApplyRequest request) {
        ActivityRow activity = findActivityRow(activityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "活动不存在"));
        if (!ActivityStatus.APPROVED.name().equals(activity.status())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "活动尚未通过管理员审核，暂不能报名");
        }
        if (LocalDateTime.now().isAfter(activity.endAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "活动已经结束，无法报名");
        }
        ApplicationRow existing = jdbc.sql("""
                SELECT id, activity_id, volunteer_id, status
                FROM activity_applications
                WHERE activity_id = :activityId AND volunteer_id = :volunteerId
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .query((rs, rowNum) -> new ApplicationRow(
                        rs.getLong("id"),
                        rs.getLong("activity_id"),
                        rs.getLong("volunteer_id"),
                        rs.getString("status")
                ))
                .optional()
                .orElse(null);
        LocalDateTime now = LocalDateTime.now();
        if (existing != null) {
            if (ReviewStatus.APPROVED.name().equals(existing.status())) {
                throw new ApiException(HttpStatus.CONFLICT, "你已经通过该活动报名");
            }
            if (ReviewStatus.PENDING_ORGANIZER.name().equals(existing.status())) {
                throw new ApiException(HttpStatus.CONFLICT, "报名申请正在等待组织者审核");
            }
            jdbc.sql("""
                    UPDATE activity_applications
                    SET note = :note, status = 'PENDING_ORGANIZER', organizer_note = NULL,
                        created_at = :createdAt, reviewed_at = NULL
                    WHERE id = :id
                    """)
                    .param("note", clean(request.note()))
                    .param("createdAt", now)
                    .param("id", existing.id())
                    .update();
            return findApplicationView(existing.id());
        }
        jdbc.sql("""
                INSERT INTO activity_applications(
                    activity_id, volunteer_id, note, status, created_at
                ) VALUES (:activityId, :volunteerId, :note, 'PENDING_ORGANIZER', :createdAt)
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .param("note", clean(request.note()))
                .param("createdAt", now)
                .update();
        Long id = jdbc.sql("""
                SELECT id FROM activity_applications
                WHERE activity_id = :activityId AND volunteer_id = :volunteerId
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .query(Long.class)
                .single();
        return findApplicationView(id);
    }

    public List<ApplicationView> listVolunteerApplications(Long volunteerId) {
        return jdbc.sql("""
                SELECT ap.id, ap.activity_id, a.title AS activity_title, ap.volunteer_id,
                       u.display_name AS volunteer_name, u.username AS volunteer_username,
                       ap.note, ap.status, ap.organizer_note, ap.created_at, ap.reviewed_at
                FROM activity_applications ap
                JOIN volunteer_activities a ON a.id = ap.activity_id
                JOIN users u ON u.id = ap.volunteer_id
                WHERE ap.volunteer_id = :volunteerId
                ORDER BY ap.created_at DESC
                """)
                .param("volunteerId", volunteerId)
                .query((rs, rowNum) -> mapApplication(rs))
                .list();
    }

    @Transactional
    public SubmissionView createSubmission(
            Long activityId,
            Long volunteerId,
            String comment,
            MultipartFile image
    ) {
        ActivityRow activity = findActivityRow(activityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "活动不存在"));
        LocalDateTime now = LocalDateTime.now();
        if (!ActivityStatus.APPROVED.name().equals(activity.status())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "活动尚未发布");
        }
        if (now.isBefore(activity.startAt()) || now.isAfter(activity.endAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "只能在活动进行期间上传活动记录");
        }
        String applicationStatus = jdbc.sql("""
                SELECT status FROM activity_applications
                WHERE activity_id = :activityId AND volunteer_id = :volunteerId
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .query(String.class)
                .optional()
                .orElse(null);
        if (!ReviewStatus.APPROVED.name().equals(applicationStatus)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "只有报名已通过且活动进行中才能上传记录");
        }
        String cleanedComment = clean(comment);
        if (cleanedComment != null && cleanedComment.length() > 1000) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "评语不能超过 1000 字");
        }
        if ((image == null || image.isEmpty()) && cleanedComment == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "请至少上传一张图片或填写评语");
        }
        FileStorageService.StoredFile stored = (image != null && !image.isEmpty())
                ? files.store(image, activityId)
                : new FileStorageService.StoredFile(null, null);
        jdbc.sql("""
                INSERT INTO activity_submissions(
                    activity_id, volunteer_id, comment_text, image_path, original_filename,
                    status, created_at
                ) VALUES (
                    :activityId, :volunteerId, :comment, :imagePath, :originalFilename,
                    'PENDING_ORGANIZER', :createdAt
                )
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .param("comment", cleanedComment)
                .param("imagePath", stored.path())
                .param("originalFilename", stored.originalFilename())
                .param("createdAt", now)
                .update();
        Long id = jdbc.sql("""
                SELECT id FROM activity_submissions
                WHERE activity_id = :activityId AND volunteer_id = :volunteerId
                ORDER BY id DESC LIMIT 1
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .query(Long.class)
                .single();
        return findSubmissionView(id);
    }

    public List<SubmissionView> listVolunteerSubmissions(Long volunteerId) {
        return jdbc.sql("""
                SELECT s.id, s.activity_id, a.title AS activity_title, s.volunteer_id,
                       u.display_name AS volunteer_name, s.comment_text, s.image_path,
                       s.original_filename, s.status, s.organizer_note, s.created_at, s.reviewed_at
                FROM activity_submissions s
                JOIN volunteer_activities a ON a.id = s.activity_id
                JOIN users u ON u.id = s.volunteer_id
                WHERE s.volunteer_id = :volunteerId
                ORDER BY s.created_at DESC
                """)
                .param("volunteerId", volunteerId)
                .query((rs, rowNum) -> mapSubmission(rs))
                .list();
    }

    public List<SubmissionView> listSubmissionsForOrganizer(Long activityId, Long organizerId) {
        getOrganizerActivity(activityId, organizerId);
        return jdbc.sql("""
                SELECT s.id, s.activity_id, a.title AS activity_title, s.volunteer_id,
                       u.display_name AS volunteer_name, s.comment_text, s.image_path,
                       s.original_filename, s.status, s.organizer_note, s.created_at, s.reviewed_at
                FROM activity_submissions s
                JOIN volunteer_activities a ON a.id = s.activity_id
                JOIN users u ON u.id = s.volunteer_id
                WHERE s.activity_id = :activityId
                ORDER BY CASE s.status WHEN 'PENDING_ORGANIZER' THEN 0 ELSE 1 END, s.created_at DESC
                """)
                .param("activityId", activityId)
                .query((rs, rowNum) -> mapSubmission(rs))
                .list();
    }

    @Transactional
    public SubmissionView reviewSubmission(Long submissionId, Long organizerId, ReviewDecision request) {
        String decision = decision(request.decision());
        SubmissionRow submission = findSubmissionRow(submissionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "活动记录不存在"));
        getOrganizerActivity(submission.activityId(), organizerId);
        jdbc.sql("""
                UPDATE activity_submissions
                SET status = :status, organizer_note = :note,
                    reviewed_by = :reviewerId, reviewed_at = :reviewedAt
                WHERE id = :id
                """)
                .param("status", decision)
                .param("note", clean(request.note()))
                .param("reviewerId", organizerId)
                .param("reviewedAt", LocalDateTime.now())
                .param("id", submissionId)
                .update();
        return findSubmissionView(submissionId);
    }

    public List<ActivityView> listActivitiesForAdmin(String statusFilter) {
        StringBuilder sql = new StringBuilder(ACTIVITY_SELECT).append(" WHERE 1 = 1");
        Map<String, Object> params = new LinkedHashMap<>();
        if (statusFilter != null && !statusFilter.isBlank()) {
            String normalized = statusFilter.trim().toUpperCase(Locale.ROOT);
            if (!isActivityStatus(normalized)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "未知的活动状态");
            }
            sql.append(" AND a.status = :status");
            params.put("status", normalized);
        }
        sql.append(" ORDER BY CASE a.status WHEN 'PENDING_ADMIN' THEN 0 ELSE 1 END, a.created_at DESC");
        JdbcClient.StatementSpec spec = jdbc.sql(sql.toString());
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            spec = spec.param(entry.getKey(), entry.getValue());
        }
        LocalDateTime now = LocalDateTime.now();
        return spec.query((rs, rowNum) -> mapActivity(rs, true, now)).list();
    }

    @Transactional
    public ActivityView reviewActivityByAdmin(Long activityId, Long adminId, ReviewDecision request) {
        String decision = decision(request.decision());
        if (!ActivityStatus.APPROVED.name().equals(decision) && !ActivityStatus.REJECTED.name().equals(decision)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "管理员只能通过或驳回活动申请");
        }
        ActivityRow activity = findActivityRow(activityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "活动申请不存在"));
        if (ActivityStatus.CANCELLED.name().equals(activity.status())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "已取消的活动不能审核");
        }
        jdbc.sql("""
                UPDATE volunteer_activities
                SET status = :status, admin_note = :note,
                    reviewed_by = :reviewedBy, reviewed_at = :reviewedAt
                WHERE id = :id
                """)
                .param("status", decision)
                .param("note", clean(request.note()))
                .param("reviewedBy", adminId)
                .param("reviewedAt", LocalDateTime.now())
                .param("id", activityId)
                .update();
        LocalDateTime now = LocalDateTime.now();
        return jdbc.sql(ACTIVITY_SELECT + " WHERE a.id = :id")
                .param("id", activityId)
                .query((rs, rowNum) -> mapActivity(rs, true, now))
                .single();
    }

    private ApplicationView findApplicationView(Long id) {
        return jdbc.sql("""
                SELECT ap.id, ap.activity_id, a.title AS activity_title, ap.volunteer_id,
                       u.display_name AS volunteer_name, u.username AS volunteer_username,
                       ap.note, ap.status, ap.organizer_note, ap.created_at, ap.reviewed_at
                FROM activity_applications ap
                JOIN volunteer_activities a ON a.id = ap.activity_id
                JOIN users u ON u.id = ap.volunteer_id
                WHERE ap.id = :id
                """)
                .param("id", id)
                .query((rs, rowNum) -> mapApplication(rs))
                .single();
    }

    private SubmissionView findSubmissionView(Long id) {
        return jdbc.sql("""
                SELECT s.id, s.activity_id, a.title AS activity_title, s.volunteer_id,
                       u.display_name AS volunteer_name, s.comment_text, s.image_path,
                       s.original_filename, s.status, s.organizer_note, s.created_at, s.reviewed_at
                FROM activity_submissions s
                JOIN volunteer_activities a ON a.id = s.activity_id
                JOIN users u ON u.id = s.volunteer_id
                WHERE s.id = :id
                """)
                .param("id", id)
                .query((rs, rowNum) -> mapSubmission(rs))
                .single();
    }

    private java.util.Optional<ApplicationRow> findApplicationRow(Long id) {
        return jdbc.sql("""
                SELECT id, activity_id, volunteer_id, status
                FROM activity_applications WHERE id = :id
                """)
                .param("id", id)
                .query((rs, rowNum) -> new ApplicationRow(
                        rs.getLong("id"),
                        rs.getLong("activity_id"),
                        rs.getLong("volunteer_id"),
                        rs.getString("status")
                ))
                .optional();
    }

    private java.util.Optional<SubmissionRow> findSubmissionRow(Long id) {
        return jdbc.sql("""
                SELECT id, activity_id, volunteer_id, status
                FROM activity_submissions WHERE id = :id
                """)
                .param("id", id)
                .query((rs, rowNum) -> new SubmissionRow(
                        rs.getLong("id"),
                        rs.getLong("activity_id"),
                        rs.getLong("volunteer_id"),
                        rs.getString("status")
                ))
                .optional();
    }

    private java.util.Optional<ActivityRow> findActivityRow(Long id) {
        return jdbc.sql("""
                SELECT id, organizer_id, status, start_at, end_at
                FROM volunteer_activities WHERE id = :id
                """)
                .param("id", id)
                .query((rs, rowNum) -> new ActivityRow(
                        rs.getLong("id"),
                        rs.getLong("organizer_id"),
                        rs.getString("status"),
                        rs.getObject("start_at", LocalDateTime.class),
                        rs.getObject("end_at", LocalDateTime.class)
                ))
                .optional();
    }

    private ActivityView mapActivity(ResultSet rs, boolean includePendingCounts, LocalDateTime now) throws SQLException {
        String status = rs.getString("status");
        LocalDateTime startAt = rs.getObject("start_at", LocalDateTime.class);
        LocalDateTime endAt = rs.getObject("end_at", LocalDateTime.class);
        boolean activeNow = ActivityStatus.APPROVED.name().equals(status)
                && !now.isBefore(startAt)
                && !now.isAfter(endAt);
        return new ActivityView(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("summary"),
                rs.getString("description"),
                rs.getString("location"),
                rs.getString("theme"),
                startAt,
                endAt,
                status,
                rs.getString("admin_note"),
                rs.getLong("organizer_id"),
                rs.getString("organizer_name"),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getLong("participant_count"),
                rs.getLong("approved_submission_count"),
                includePendingCounts ? rs.getLong("pending_application_count") : 0L,
                includePendingCounts ? rs.getLong("pending_submission_count") : 0L,
                activeNow
        );
    }

    private ApplicationView mapApplication(ResultSet rs) throws SQLException {
        return new ApplicationView(
                rs.getLong("id"),
                rs.getLong("activity_id"),
                rs.getString("activity_title"),
                rs.getLong("volunteer_id"),
                rs.getString("volunteer_name"),
                rs.getString("volunteer_username"),
                rs.getString("note"),
                rs.getString("status"),
                rs.getString("organizer_note"),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getObject("reviewed_at", LocalDateTime.class)
        );
    }

    private SubmissionView mapSubmission(ResultSet rs) throws SQLException {
        return new SubmissionView(
                rs.getLong("id"),
                rs.getLong("activity_id"),
                rs.getString("activity_title"),
                rs.getLong("volunteer_id"),
                rs.getString("volunteer_name"),
                rs.getString("comment_text"),
                rs.getString("image_path"),
                rs.getString("original_filename"),
                rs.getString("status"),
                rs.getString("organizer_note"),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getObject("reviewed_at", LocalDateTime.class)
        );
    }

    private String normalizeTheme(String theme) {
        if (theme == null || theme.isBlank()) return "MEMORY";
        String normalized = theme.trim().toUpperCase(Locale.ROOT);
        if (!THEMES.contains(normalized)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "不支持的活动主题");
        }
        return normalized;
    }

    private String decision(String raw) {
        String value = raw == null ? "" : raw.trim().toUpperCase(Locale.ROOT);
        if (!ReviewStatus.APPROVED.name().equals(value) && !ReviewStatus.REJECTED.name().equals(value)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "审核结果只能是通过或驳回");
        }
        return value;
    }

    private boolean isActivityStatus(String value) {
        try {
            ActivityStatus.valueOf(value);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }

    private record ActivityRow(
            Long id,
            Long organizerId,
            String status,
            LocalDateTime startAt,
            LocalDateTime endAt
    ) {}

    private record ApplicationRow(
            Long id,
            Long activityId,
            Long volunteerId,
            String status
    ) {}

    private record SubmissionRow(
            Long id,
            Long activityId,
            Long volunteerId,
            String status
    ) {}
}
