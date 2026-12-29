package trazzo.back.saasglobal.infrastructure.adapters.out.provisioning;

import java.util.regex.Pattern;

/**
 * Tenant schema name that is safe to concatenate into DDL, where JDBC bind parameters
 * are not allowed: an instance cannot exist unless the name passed the allow-list.
 */
record SchemaIdentifier(String name) {

    private static final Pattern VALID_SCHEMA = Pattern.compile("^[a-z0-9_]+$");

    SchemaIdentifier {
        if (name == null || !VALID_SCHEMA.matcher(name).matches()) {
            throw new TenantProvisioningException("Identifier contains unsafe characters: " + name, null);
        }
    }

    String quoted() {
        return "\"" + name + "\"";
    }
}
