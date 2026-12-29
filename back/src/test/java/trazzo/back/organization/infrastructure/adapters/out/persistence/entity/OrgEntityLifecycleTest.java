package trazzo.back.organization.infrastructure.adapters.out.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class OrgEntityLifecycleTest {

    private static final LocalDateTime PAST = LocalDateTime.of(2020, 1, 1, 0, 0);

    private static LocalDateTime now() {
        return LocalDateTime.now(ZoneId.systemDefault());
    }

    @Test
    void orgAuditableEntity_onCreateStampsBothDates_onUpdateOnlyMovesUpdatedAt() {
        var entity = new OrgAuditableEntity() { };
        var before = now();

        entity.onCreate();

        assertThat(entity.getCreatedAt()).isBetween(before, now());
        assertThat(entity.getUpdatedAt()).isBetween(before, now());

        entity.setCreatedAt(PAST);
        entity.setUpdatedAt(PAST);
        entity.onUpdate();

        assertThat(entity.getCreatedAt()).isEqualTo(PAST);
        assertThat(entity.getUpdatedAt()).isBetween(before, now());
    }

    @Test
    void rolePermissionsEntity_onCreateStampsCreatedAt() {
        var entity = new RolePermissionsEntity();
        var before = now();

        entity.onCreate();

        assertThat(entity.getCreatedAt()).isBetween(before, now());
    }

    @Test
    void tenantUserRoleEntity_onCreateStampsCreatedAt() {
        var entity = new TenantUserRoleEntity();
        var before = now();

        entity.onCreate();

        assertThat(entity.getCreatedAt()).isBetween(before, now());
    }
}
