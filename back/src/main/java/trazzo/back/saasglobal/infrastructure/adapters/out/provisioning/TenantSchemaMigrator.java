package trazzo.back.saasglobal.infrastructure.adapters.out.provisioning;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

/**
 * On startup, applies any pending {@code db/tenant/migration/*.sql} scripts to every
 * activated tenant's schema, using the app's single physical database (schema-based
 * multi-tenancy) rather than a separate connection per tenant.
 *
 * Ordered after TenantDataSeeder (@Order(1)): without an explicit order, Spring's
 * ApplicationRunner/CommandLineRunner execution order is not guaranteed, so this could
 * run before the local-dev demo tenant is created — finding zero activated tenants and
 * silently doing nothing (no log line, no error) instead of seeding its schema.
 */
@Slf4j
@Component
@Order(2)
public class TenantSchemaMigrator implements ApplicationRunner {

    private static final String MIGRATION_PATH = "db/tenant/migration/";

    private final JdbcTemplate jdbc;
    private final DataSource rawDataSource;
    private final ResourcePatternResolver resourceResolver;

    public TenantSchemaMigrator(
            JdbcTemplate jdbc,
            @Qualifier("rawDataSource") DataSource rawDataSource,
            ResourcePatternResolver resourceResolver
    ) {
        this.jdbc = jdbc;
        this.rawDataSource = rawDataSource;
        this.resourceResolver = resourceResolver;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<Map<String, Object>> tenants = jdbc.queryForList("""
                SELECT t.id, ts.schema_name
                FROM tenants t
                JOIN tenant_settings ts ON ts.tenant_id = t.id
                WHERE t.activated_at IS NOT NULL AND t.deleted_at IS NULL
                """);

        if (tenants.isEmpty()) {
            log.info("No activated tenants found; nothing to migrate.");
            return;
        }

        for (Map<String, Object> row : tenants) {
            String tenantId = row.get("id") != null ? row.get("id").toString() : "unknown";
            String schemaName = (String) row.get("schema_name");
            try {
                migrateTenant(tenantId, new SchemaIdentifier(schemaName));
            } catch (Exception e) {
                log.error("Failed to migrate tenant {} (schema {}): {}", tenantId, schemaName, e.getMessage());
            }
        }
    }

    // SchemaIdentifier only holds allow-listed names, so it is safe to concatenate;
    // SET search_path cannot use a JDBC bind parameter for the identifier.
    @SuppressWarnings("java:S2077")
    private void migrateTenant(String tenantId, SchemaIdentifier schema) {
        try (Connection conn = rawDataSource.getConnection()) {
            try (Statement stmt = conn.createStatement()) {
                // public is functionally redundant for gen_random_uuid() (pg_catalog-builtin
                // since PG13, always implicitly searched first) but kept for defense in depth
                // and to match TenantAwareDataSource's runtime search_path exactly.
                stmt.execute("SET search_path TO " + schema.quoted() + ", public");
            }
            Resource[] resources = resourceResolver.getResources("classpath:" + MIGRATION_PATH + "*.sql");
            // Each script runs independently: this migrator has no per-tenant applied-migration
            // tracking (every script re-runs on every startup), so one broken/non-idempotent
            // script must not prevent unrelated later scripts from ever being applied.
            List.of(resources).stream()
                    .sorted(Comparator.comparing(Resource::getFilename))
                    .forEach(script -> {
                        try {
                            ScriptUtils.executeSqlScript(conn, script);
                            log.info("Executed {} on tenant {} (schema {})", script.getFilename(), tenantId, schema.name());
                        } catch (Exception e) {
                            log.error("Failed to execute {} on tenant {} (schema {}): {}",
                                    script.getFilename(), tenantId, schema.name(), e.getMessage());
                        }
                    });
            log.info("Migrated tenant {} (schema {})", tenantId, schema.name());
        } catch (SQLException | IOException e) {
            throw new TenantProvisioningException("Failed to migrate tenant schema: " + schema.name(), e);
        }
    }
}
