package com.wan.ems.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DbConfig {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = DbConfig.class.getResourceAsStream("/application.properties")) {
            if (in == null) {
                throw new IllegalStateException("application.properties was not found");
            }
            PROPERTIES.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "MySQL JDBC driver is missing. Reload the Maven project in IntelliJ IDEA.", e);
        }
    }

    private DbConfig() {
    }

    public static String url() {
        return value("db.url", "spring.datasource.url");
    }

    public static String user() {
        return value("db.user", "spring.datasource.username");
    }

    public static String password() {
        return value("db.password", "spring.datasource.password");
    }

    private static String value(String key, String springKey) {
        String raw = System.getProperty(key);
        if (raw == null || raw.isBlank()) {
            raw = PROPERTIES.getProperty(key);
        }
        if (raw != null && raw.startsWith("${") && raw.endsWith("}")) {
            String referencedKey = raw.substring(2, raw.length() - 1);
            raw = System.getProperty(referencedKey, PROPERTIES.getProperty(referencedKey));
        }
        if (raw == null || raw.isBlank()) {
            raw = System.getProperty(springKey, PROPERTIES.getProperty(springKey));
        }
        if (raw == null || raw.isBlank()) {
            throw new IllegalStateException("Missing database property: " + key);
        }
        return raw;
    }
}
