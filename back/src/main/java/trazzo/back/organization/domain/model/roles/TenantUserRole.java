package trazzo.back.organization.domain.model.roles;

import lombok.Getter;
import trazzo.back.organization.domain.OrgValidation;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Getter
public class TenantUserRole {

    private final Long id;
    private final Long tenantUserId;
    private final String roleId;
    private final Long departmentId;
    private final LocalDateTime createdAt;

    private TenantUserRole(Long id, Long tenantUserId, String roleId, Long departmentId, LocalDateTime createdAt) {
        this.id = id;
        this.tenantUserId = OrgValidation.requireId(tenantUserId, "tenantUserId");
        this.roleId = OrgValidation.requireText(roleId, "roleId");
        this.departmentId = departmentId;
        this.createdAt = createdAt;
    }

    public static TenantUserRole create(Long tenantUserId, String roleId, Long departmentId) {
        return new TenantUserRole(null, tenantUserId, roleId, departmentId, LocalDateTime.now(ZoneId.systemDefault()));
    }

    public static TenantUserRole restore(Long id, Long tenantUserId, String roleId,
                                          Long departmentId, LocalDateTime createdAt) {
        return new TenantUserRole(id, tenantUserId, roleId, departmentId, createdAt);
    }
}
