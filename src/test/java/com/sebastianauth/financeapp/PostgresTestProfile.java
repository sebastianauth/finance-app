package com.sebastianauth.financeapp;

import io.quarkus.test.junit.QuarkusTestProfile;

import java.util.HashMap;
import java.util.Map;

public class PostgresTestProfile implements QuarkusTestProfile {

    @Override
    public Map<String, String> getConfigOverrides() {
        Map<String, String> config = new HashMap<>();
        config.put("quarkus.datasource.db-kind", "postgresql");
        config.put("quarkus.datasource.jdbc.url", System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/finance_app"));
        config.put("quarkus.datasource.username", System.getenv().getOrDefault("DB_USERNAME", "finance_app"));
        config.put("quarkus.datasource.password", System.getenv().getOrDefault("DB_PASSWORD", ""));
        config.put("quarkus.hibernate-orm.schema-management.strategy", "validate");
        config.put("quarkus.flyway.migrate-at-start", "true");
        config.put("quarkus.flyway.locations", "classpath:db/migration");
        return config;
    }
}
