package com.wan.ems.db;

import com.wan.ems.config.DbConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyDatabaseConnectionTest {
    @Test
    void swingConfigurationResolvesToARealJdbcUrl() {
        assertTrue(DbConfig.url().startsWith("jdbc:mysql://"));
        assertEquals("academic_app", DbConfig.user());
    }

    @Test
    void swingDatabaseConnectionIsAvailable() {
        assertTrue(Database.ping(), "The standalone Swing JDBC connection should succeed");
    }
}
