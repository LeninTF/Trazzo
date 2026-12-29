package trazzo.back.audit.infrastructure.adapters.out.persistence.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class AuditEntityLifecycleTest {

    private static final LocalDateTime PAST = LocalDateTime.of(2020, 1, 1, 0, 0);

    private static LocalDateTime now() {
        return LocalDateTime.now(ZoneId.systemDefault());
    }

    @Test
    void logInHistoryEntity_onCreateStampsDateWhenMissing() {
        var entity = new LogInHistoryEntity();
        var before = now();

        entity.onCreate();

        assertThat(entity.getCreatedAt()).isBetween(before, now());
    }

    @Test
    void logInHistoryEntity_onCreateKeepsProvidedDate() {
        var entity = new LogInHistoryEntity();
        entity.setCreatedAt(PAST);

        entity.onCreate();

        assertThat(entity.getCreatedAt()).isEqualTo(PAST);
    }

    @Test
    void sessionEntity_onCreateStampsBothDates_onUpdateOnlyMovesUpdatedAt() {
        var entity = new SessionEntity();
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
    void systemAuditEntity_onCreateStampsDateWhenMissing() {
        var entity = new SystemAuditEntity();
        var before = now();

        entity.onCreate();

        assertThat(entity.getDate()).isBetween(before, now());
    }

    @Test
    void systemAuditEntity_onCreateKeepsProvidedDate() {
        var entity = new SystemAuditEntity();
        entity.setDate(PAST);

        entity.onCreate();

        assertThat(entity.getDate()).isEqualTo(PAST);
    }
}
