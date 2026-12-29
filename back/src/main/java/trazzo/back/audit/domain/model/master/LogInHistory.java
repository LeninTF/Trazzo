package trazzo.back.audit.domain.model.master;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class LogInHistory {
    private final String id;
    private final String userId;
    private final String attemptedEmail;
    private final StatusLogin status;
    private final String ipAddress;
    private final String userAgent;
    private final LocalDateTime createdAt;

    public LogInHistory(
            String id,
            String userId,
            String attemptedEmail,
            StatusLogin status,
            String ipAddress,
            String userAgent,
            LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.attemptedEmail = attemptedEmail;
        this.status = status;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.createdAt = createdAt;
    }
}
