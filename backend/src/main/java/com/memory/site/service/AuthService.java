package com.memory.site.service;

import com.memory.site.config.ApiException;
import com.memory.site.domain.Enums.Role;
import com.memory.site.dto.Dtos.AuthResponse;
import com.memory.site.dto.Dtos.LoginRequest;
import com.memory.site.dto.Dtos.RegisterRequest;
import com.memory.site.dto.Dtos.UserView;
import com.memory.site.security.AuthPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    private final JdbcClient jdbc;
    private final PasswordEncoder passwordEncoder;

    public AuthService(JdbcClient jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = normalizeUsername(request.username());
        String role = request.role() == null ? "" : request.role().trim().toUpperCase(Locale.ROOT);
        if (!Role.VOLUNTEER.name().equals(role) && !Role.ORGANIZER.name().equals(role)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "只能注册志愿者或组织者账号");
        }
        if (findRowByUsername(username).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "用户名已存在");
        }
        String displayName = request.displayName().trim();
        String contact = clean(request.contact());
        LocalDateTime now = LocalDateTime.now();
        jdbc.sql("""
                INSERT INTO users(username, password_hash, display_name, role, contact, enabled, created_at)
                VALUES (:username, :passwordHash, :displayName, :role, :contact, TRUE, :createdAt)
                """)
                .param("username", username)
                .param("passwordHash", passwordEncoder.encode(request.password()))
                .param("displayName", displayName)
                .param("role", role)
                .param("contact", contact)
                .param("createdAt", now)
                .update();
        UserRow user = findRowByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "账号创建失败"));
        return createSession(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String username = normalizeUsername(request.username());
        UserRow user = findRowByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "用户名或密码错误"));
        if (!Boolean.TRUE.equals(user.enabled()) || !passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        jdbc.sql("DELETE FROM auth_sessions WHERE expires_at < :now")
                .param("now", LocalDateTime.now())
                .update();
        return createSession(user);
    }

    public Optional<AuthPrincipal> principalFromToken(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        return jdbc.sql("""
                SELECT u.id, u.username, u.display_name, u.role, u.contact, s.token
                FROM auth_sessions s
                JOIN users u ON u.id = s.user_id
                WHERE s.token = :token AND s.expires_at > :now AND u.enabled = TRUE
                """)
                .param("token", token)
                .param("now", LocalDateTime.now())
                .query((rs, rowNum) -> new AuthPrincipal(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("display_name"),
                        rs.getString("role"),
                        rs.getString("contact"),
                        rs.getString("token")
                ))
                .optional();
    }

    public void logout(String token) {
        if (token == null || token.isBlank()) return;
        jdbc.sql("DELETE FROM auth_sessions WHERE token = :token")
                .param("token", token)
                .update();
    }

    public List<UserView> listUsers() {
        return jdbc.sql("""
                SELECT id, username, display_name, role, contact
                FROM users
                ORDER BY created_at DESC
                """)
                .query((rs, rowNum) -> new UserView(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("display_name"),
                        rs.getString("role"),
                        rs.getString("contact")
                ))
                .list();
    }

    public UserView toView(AuthPrincipal principal) {
        return new UserView(
                principal.id(),
                principal.username(),
                principal.displayName(),
                principal.role(),
                principal.contact()
        );
    }

    private AuthResponse createSession(UserRow user) {
        String token = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        jdbc.sql("""
                INSERT INTO auth_sessions(token, user_id, expires_at, created_at)
                VALUES (:token, :userId, :expiresAt, :createdAt)
                """)
                .param("token", token)
                .param("userId", user.id())
                .param("expiresAt", now.plusDays(7))
                .param("createdAt", now)
                .update();
        return new AuthResponse(token, new UserView(user.id(), user.username(), user.displayName(), user.role(), user.contact()));
    }

    private Optional<UserRow> findRowByUsername(String username) {
        return jdbc.sql("""
                SELECT id, username, password_hash, display_name, role, contact, enabled
                FROM users
                WHERE username = :username
                """)
                .param("username", username)
                .query((rs, rowNum) -> new UserRow(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("display_name"),
                        rs.getString("role"),
                        rs.getString("contact"),
                        rs.getBoolean("enabled")
                ))
                .optional();
    }

    private String normalizeUsername(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }

    private record UserRow(
            Long id,
            String username,
            String passwordHash,
            String displayName,
            String role,
            String contact,
            Boolean enabled
    ) {}
}
