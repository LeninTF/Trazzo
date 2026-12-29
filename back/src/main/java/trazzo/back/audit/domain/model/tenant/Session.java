package trazzo.back.audit.domain.model.tenant;

import java.time.LocalDateTime;
import java.time.ZoneId;

import lombok.Getter;

@Getter
public class Session {
    private final Long id;
    private final String tenantUserId;
    private final String refreshTokenHash;
    private final String ipAddress;
    private final String userAgent;
    private final String deviceFingerprint;
    private final LocalDateTime loginAt;
    private final LocalDateTime lasActivityAt;
    private final LocalDateTime logoutAt;
    private final LocalDateTime expiresAt;
    private final SessionState state;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public Session(
            Long id,
            String tenantUserId,
            String refreshTokenHash,
            String ipAddress,
            String userAgent,
            String deviceFingerprint,
            LocalDateTime loginAt,
            LocalDateTime lasActivityAt,
            LocalDateTime logoutAt,
            LocalDateTime expiresAt,
            SessionState state,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        requireText(tenantUserId, "Tenant user id is required.");
        requireText(refreshTokenHash, "Refresh token hash is required.");
        requireText(ipAddress, "IP address is required.");
        requireText(userAgent, "User agent is required.");
        validateDates(loginAt, lasActivityAt, logoutAt, expiresAt);
        validateState(state, logoutAt, expiresAt);

        this.id = id;
        this.tenantUserId = tenantUserId;
        this.refreshTokenHash = refreshTokenHash;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.deviceFingerprint = deviceFingerprint;
        this.loginAt = loginAt;
        this.lasActivityAt = lasActivityAt;
        this.logoutAt = logoutAt;
        this.expiresAt = expiresAt;
        this.state = state;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private static void validateDates(LocalDateTime loginAt, LocalDateTime lasActivityAt,
                                      LocalDateTime logoutAt, LocalDateTime expiresAt) {
        if (loginAt == null) {
            throw new IllegalArgumentException("Login date is required.");
        }
        if (expiresAt == null) {
            throw new IllegalArgumentException("Expiration date is required.");
        }
        if (expiresAt.isBefore(loginAt)) {
            throw new IllegalArgumentException("Expiration date cannot be before login date.");
        }
        if (!expiresAt.isAfter(loginAt)) {
            throw new IllegalArgumentException("Expiration date must be after login date.");
        }
        if (logoutAt != null && logoutAt.isBefore(loginAt)) {
            throw new IllegalArgumentException("Logout date cannot be before login date.");
        }
        if (lasActivityAt != null && lasActivityAt.isBefore(loginAt)) {
            throw new IllegalArgumentException("Last activity cannot be before login.");
        }
    }

    private static void validateState(SessionState state, LocalDateTime logoutAt, LocalDateTime expiresAt) {
        if (state == null) {
            throw new IllegalArgumentException("Session state is required.");
        }
        if (state == SessionState.LOGGED_OUT && logoutAt == null) {
            throw new IllegalArgumentException("Logged out session must have logout date.");
        }
        if (state == SessionState.ACTIVE && logoutAt != null) {
            throw new IllegalArgumentException("Active session cannot have logout date.");
        }
        if (state == SessionState.EXPIRED && expiresAt.isAfter(LocalDateTime.now(ZoneId.systemDefault()))) {
            throw new IllegalArgumentException("Session is not expired yet.");
        }
    }
}
