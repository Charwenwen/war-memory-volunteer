package com.memory.site.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class SeedService implements ApplicationRunner {
    private final JdbcClient jdbc;
    private final PasswordEncoder passwordEncoder;

    public SeedService(JdbcClient jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Integer count = jdbc.sql("SELECT COUNT(*) FROM users").query(Integer.class).single();
        if (count != null && count > 0) return;

        LocalDateTime now = LocalDateTime.now();
        Long adminId = insertUser("admin", "123", "系统管理员", "ADMIN", "admin@memory.local", now.minusDays(10));
        Long organizerId = insertUser("organizer_demo", "123456", "和平记忆志愿服务中心", "ORGANIZER", "organizer@memory.local", now.minusDays(8));
        Long volunteerId = insertUser("volunteer_demo", "123456", "青年志愿者小林", "VOLUNTEER", "volunteer@memory.local", now.minusDays(7));
        Long volunteer2Id = insertUser("volunteer_lin", "123456", "史料整理志愿者林同学", "VOLUNTEER", "lin@memory.local", now.minusDays(6));

        Long activeId = insertActivity(
                organizerId,
                "和平记忆·史料整理志愿计划",
                "围绕南京大屠杀档案、抗战口述史与纪念空间资料，开展线上整理、文字校对与主题传播。",
                """
                本活动由和平记忆志愿服务中心发起，面向青年志愿者开放。参与者将在活动期间完成史料目录整理、人物年表校对、公开档案链接核验与主题短文撰写，并在活动页面分享带有评语的现场或工作记录。
                活动所涉内容以国家档案局、侵华日军南京大屠杀遇难同胞纪念馆、UNESCO 世界记忆名录及公开学术资料为基础。所有上传内容须经组织者审核后方可公开展示。
                志愿者的工作重点是尊重史实、标注来源、避免传播未经核实的信息，并以克制、准确的语言向公众讲述抗战历史与和平价值。
                """,
                "线上 + 南京",
                "ARCHIVE",
                now.minusDays(4),
                now.plusDays(12),
                "APPROVED",
                "已核验活动内容与组织者资质，同意开展。",
                adminId,
                now.minusDays(5)
        );
        Long oralId = insertActivity(
                organizerId,
                "抗战口述史采集与校对",
                "学习口述史访谈伦理、录音整理与文本校对方法，协助完成公开口述资料的规范化整理。",
                """
                活动面向具备基础文字整理能力的志愿者。参与者将学习口述史访谈提纲设计、授权确认、时间线校对与方言词汇标注，并在线完成已授权口述材料的整理任务。
                活动强调对受访者及其家庭的尊重：不得擅自公开隐私信息，不得改写原意，所有成果须经过组织者复核。
                """,
                "南京 / 线上",
                "ORAL_HISTORY",
                now.plusDays(5),
                now.plusDays(25),
                "APPROVED",
                "同意开展，请组织者做好志愿者培训与内容审核。",
                adminId,
                now.minusDays(3)
        );
        Long tourId = insertActivity(
                organizerId,
                "纪念馆志愿讲解与导览服务",
                "在纪念空间开展秩序引导、资料发放与主题讲解辅助服务，让参观者更准确理解展览内容。",
                """
                志愿者将在统一培训后参与纪念馆参观路线引导、展览资料发放与基础问询服务。具备讲解能力的志愿者可在组织者审核讲稿后参与公益讲解辅助。
                服务期间请保持庄重，不追逐热点、不进行商业拍摄，所有现场记录与感言需经组织者审核后发布。
                """,
                "侵华日军南京大屠杀遇难同胞纪念馆周边",
                "TOUR",
                now.plusDays(8),
                now.plusDays(32),
                "APPROVED",
                "同意开展，请落实岗前培训与现场安全责任。",
                adminId,
                now.minusDays(2)
        );
        insertActivity(
                organizerId,
                "社区抗战史料数字归档工作坊",
                "面向社区居民征集老照片、家书与抗战记忆线索，协助完成数字化扫描、授权登记与目录整理。",
                """
                活动计划在社区公共文化空间开展，邀请居民携带可公开分享的历史照片、报刊、家书等资料，由志愿者协助扫描、登记来源并建立数字目录。
                所有资料须签署授权说明；涉及个人隐私或权属不明的资料暂不公开展示。
                """,
                "南京市鼓楼区社区文化站",
                "EDUCATION",
                now.plusDays(14),
                now.plusDays(24),
                "PENDING_ADMIN",
                null,
                null,
                now.minusDays(1)
        );
        insertActivity(
                organizerId,
                "校园和平教育主题宣讲",
                "结合抗战历程、南京大屠杀档案与战后审判资料，面向中学生开展史料阅读与和平教育主题活动。",
                """
                活动拟邀请历史教师、档案工作者与志愿者共同设计模块化宣讲课程，引导学生理解史料来源、证据链和历史记忆的意义。
                课程不渲染仇恨，不使用血腥影像，重点训练学生查证事实、辨别信息与珍视和平的能力。
                """,
                "南京市部分中学",
                "EDUCATION",
                now.plusDays(20),
                now.plusDays(36),
                "PENDING_ADMIN",
                null,
                null,
                now.minusHours(10)
        );

        insertApplication(activeId, volunteerId, "具备档案目录整理经验，希望参与南京大屠杀公开史料的校对与整理。", "APPROVED", "欢迎加入，请从档案选萃目录任务开始。", now.minusDays(3), now.minusDays(2));
        insertApplication(activeId, volunteer2Id, "参与过校史馆资料整理，可以协助人物年表与来源链接核验。", "APPROVED", "已通过，请按照任务包要求完成校对。", now.minusDays(2), now.minusDays(1));
        insertApplication(oralId, volunteerId, "希望学习口述史访谈伦理和文本校对。", "PENDING_ORGANIZER", null, now.minusDays(1), null);
        insertApplication(oralId, volunteer2Id, "有文字编辑经验，希望参与时间线与方言词汇标注。", "APPROVED", "通过，活动开始前会发送培训材料。", now.minusDays(2), now.minusDays(1));
        insertApplication(tourId, volunteerId, "普通话较好，愿意参与展览资料发放和参观秩序引导。", "PENDING_ORGANIZER", null, now.minusHours(18), null);

        insertSubmission(
                activeId,
                volunteerId,
                "整理了《南京大屠杀档案选萃》第三至第五集的资料卡，重点核对了国际安全区成员姓名、档案来源与时间节点，并把无法确认的年份单独标记复核。",
                "/uploads/seed/committee-1937.jpg",
                "committee-1937.jpg",
                "APPROVED",
                "内容真实、来源标注清楚，已通过审核并公开展示。",
                organizerId,
                now.minusDays(2),
                now.minusDays(1)
        );
        insertSubmission(
                activeId,
                volunteer2Id,
                "完成了幸存者证言关键词校对，对“南京安全区”“金陵女子文理学院”“程瑞芳日记”等条目补充了出处和阅读提示。",
                "/uploads/seed/survivors.jpg",
                "survivors.jpg",
                "APPROVED",
                "已核对专名与年份，内容符合活动要求。",
                organizerId,
                now.minusDays(2),
                now.minusHours(14)
        );
        insertSubmission(
                activeId,
                volunteer2Id,
                "补充整理了约翰·拉贝故居与南京安全区的公开资料，并撰写了一段面向青少年的导览说明，等待组织者审核。",
                "/uploads/seed/rabe-house.jpg",
                "rabe-house.jpg",
                "PENDING_ORGANIZER",
                null,
                organizerId,
                now.minusHours(7),
                null
        );
    }

    private Long insertUser(
            String username,
            String rawPassword,
            String displayName,
            String role,
            String contact,
            LocalDateTime createdAt
    ) {
        jdbc.sql("""
                INSERT INTO users(username, password_hash, display_name, role, contact, enabled, created_at)
                VALUES (:username, :passwordHash, :displayName, :role, :contact, TRUE, :createdAt)
                """)
                .param("username", username)
                .param("passwordHash", passwordEncoder.encode(rawPassword))
                .param("displayName", displayName)
                .param("role", role)
                .param("contact", contact)
                .param("createdAt", createdAt)
                .update();
        return userId(username);
    }

    private Long insertActivity(
            Long organizerId,
            String title,
            String summary,
            String description,
            String location,
            String theme,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String status,
            String adminNote,
            Long reviewerId,
            LocalDateTime createdAt
    ) {
        jdbc.sql("""
                INSERT INTO volunteer_activities(
                    title, summary, description, location, theme, start_at, end_at,
                    organizer_id, status, admin_note, reviewed_by, reviewed_at, created_at
                ) VALUES (
                    :title, :summary, :description, :location, :theme, :startAt, :endAt,
                    :organizerId, :status, :adminNote, :reviewerId, :reviewedAt, :createdAt
                )
                """)
                .param("title", title)
                .param("summary", summary)
                .param("description", description.trim())
                .param("location", location)
                .param("theme", theme)
                .param("startAt", startAt)
                .param("endAt", endAt)
                .param("organizerId", organizerId)
                .param("status", status)
                .param("adminNote", adminNote)
                .param("reviewerId", reviewerId)
                .param("reviewedAt", reviewerId == null ? null : createdAt.plusHours(2))
                .param("createdAt", createdAt)
                .update();
        return jdbc.sql("""
                SELECT id FROM volunteer_activities
                WHERE organizer_id = :organizerId AND title = :title
                ORDER BY id DESC LIMIT 1
                """)
                .param("organizerId", organizerId)
                .param("title", title)
                .query(Long.class)
                .single();
    }

    private void insertApplication(
            Long activityId,
            Long volunteerId,
            String note,
            String status,
            String organizerNote,
            LocalDateTime createdAt,
            LocalDateTime reviewedAt
    ) {
        jdbc.sql("""
                INSERT INTO activity_applications(
                    activity_id, volunteer_id, note, status, organizer_note, created_at, reviewed_at
                ) VALUES (
                    :activityId, :volunteerId, :note, :status, :organizerNote, :createdAt, :reviewedAt
                )
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .param("note", note)
                .param("status", status)
                .param("organizerNote", organizerNote)
                .param("createdAt", createdAt)
                .param("reviewedAt", reviewedAt)
                .update();
    }

    private void insertSubmission(
            Long activityId,
            Long volunteerId,
            String comment,
            String imagePath,
            String originalFilename,
            String status,
            String organizerNote,
            Long reviewerId,
            LocalDateTime createdAt,
            LocalDateTime reviewedAt
    ) {
        jdbc.sql("""
                INSERT INTO activity_submissions(
                    activity_id, volunteer_id, comment_text, image_path, original_filename,
                    status, organizer_note, reviewed_by, created_at, reviewed_at
                ) VALUES (
                    :activityId, :volunteerId, :comment, :imagePath, :originalFilename,
                    :status, :organizerNote, :reviewerId, :createdAt, :reviewedAt
                )
                """)
                .param("activityId", activityId)
                .param("volunteerId", volunteerId)
                .param("comment", comment)
                .param("imagePath", imagePath)
                .param("originalFilename", originalFilename)
                .param("status", status)
                .param("organizerNote", organizerNote)
                .param("reviewerId", reviewerId)
                .param("createdAt", createdAt)
                .param("reviewedAt", reviewedAt)
                .update();
    }

    private Long userId(String username) {
        return jdbc.sql("SELECT id FROM users WHERE username = :username")
                .param("username", username)
                .query(Long.class)
                .single();
    }
}
