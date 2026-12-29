package trazzo.back.audit.domain.model.tenant;

import java.time.LocalDateTime;
import java.util.Map;

import lombok.Getter;

@Getter

public class SystemAudit {
    private final Long id;
    private final String userTenantId;
    private final SystemActions systemActions;
    private final String module;
    private final String entity;
    private final String entityId;
    private final HttpMethod httpMethod;
    private final String endpoint;
    private final String description;
    private final Map<String, Object> previousValue;
    private final Map<String, Object> newValue;
    private final String ipAddress;
    private final String result;
    private final LocalDateTime createdAt;

    public SystemAudit(
            Long id,
            String userTenantId,
            SystemActions systemActions,
            String module,
            String entity,
            String entityId,
            HttpMethod httpMethod,
            String endpoint,
            String description,
            Map<String, Object> previousValue,
            Map<String, Object> newValue,
            String ipAddress,
            String result,
            LocalDateTime createdAt) {
        this.id = id;
        this.userTenantId = userTenantId;
        this.systemActions = systemActions;
        this.module = module;
        this.entity = entity;
        this.entityId = entityId;
        this.httpMethod = httpMethod;
        this.endpoint = endpoint;
        this.description = description;
        this.previousValue = previousValue;
        this.newValue = newValue;
        this.ipAddress = ipAddress;
        this.result = result;
        this.createdAt = createdAt;
    }

}
