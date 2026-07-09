package com.wan.ems.service;

import com.wan.ems.entity.EntityDefinition;
import com.wan.ems.entity.EntityRegistry;
import com.wan.ems.entity.FieldDefinition;
import com.wan.ems.mqtt.MqttMessagingService;
import com.wan.ems.security.Role;
import com.wan.ems.util.HashUtil;
import com.wan.ems.web.LoggedInUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.*;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class EntityService {
    private final JdbcTemplate jdbcTemplate;
    private final EntityRegistry registry;
    private final MqttMessagingService mqtt;

    public EntityService(JdbcTemplate jdbcTemplate, EntityRegistry registry, MqttMessagingService mqtt) {
        this.jdbcTemplate = jdbcTemplate;
        this.registry = registry;
        this.mqtt = mqtt;
    }

    public List<Map<String, Object>> list(String entityName, String keyword) {
        EntityDefinition definition = registry.require(entityName);
        String columns = "id," + String.join(",", fieldNames(definition));
        if ("users".equals(entityName)) {
            columns = columns.replace("password_hash", "'********' AS password_hash");
        }
        StringBuilder sql = new StringBuilder("SELECT ").append(columns)
                .append(" FROM ").append(definition.table());
        List<Object> arguments = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" WHERE ");
            StringJoiner conditions = new StringJoiner(" OR ");
            for (FieldDefinition field : definition.fields()) {
                conditions.add("CAST(" + field.name() + " AS CHAR) LIKE ?");
                arguments.add("%" + keyword.trim() + "%");
            }
            sql.append(conditions);
        }
        sql.append(" ORDER BY id DESC LIMIT 500");
        return jdbcTemplate.queryForList(sql.toString(), arguments.toArray());
    }

    public Map<String, Object> create(String entityName, Map<String, Object> payload, LoggedInUser user) {
        EntityDefinition definition = registry.require(entityName);
        requireWrite(user, entityName);
        List<String> fields = fieldNames(definition);
        List<Object> values = values(definition, payload, false);
        String sql = "INSERT INTO " + definition.table() + " (" + String.join(",", fields) + ") VALUES (" +
                String.join(",", Collections.nCopies(fields.size(), "?")) + ")";
        org.springframework.jdbc.support.GeneratedKeyHolder keyHolder =
                new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < values.size(); i++) {
                statement.setObject(i + 1, values.get(i));
            }
            return statement;
        }, keyHolder);
        Number id = keyHolder.getKey();
        mqtt.publishEntityEvent("CREATED", entityName, id, user.username());
        return Map.of("id", id == null ? -1 : id.longValue(), "success", true);
    }

    public Map<String, Object> update(String entityName, long id, Map<String, Object> payload,
                                      LoggedInUser user) {
        EntityDefinition definition = registry.require(entityName);
        requireWrite(user, entityName);
        List<String> assignments = new ArrayList<>();
        List<Object> arguments = new ArrayList<>();
        for (FieldDefinition field : definition.fields()) {
            if (!payload.containsKey(field.name())) {
                continue;
            }
            Object value = normalize(field, payload.get(field.name()), true);
            if ("password_hash".equals(field.name()) && value == null) {
                continue;
            }
            assignments.add(field.name() + "=?");
            arguments.add(value);
        }
        if (assignments.isEmpty()) {
            return Map.of("id", id, "success", true);
        }
        arguments.add(id);
        jdbcTemplate.update("UPDATE " + definition.table() + " SET " +
                String.join(",", assignments) + " WHERE id=?", arguments.toArray());
        mqtt.publishEntityEvent("UPDATED", entityName, id, user.username());
        return Map.of("id", id, "success", true);
    }

    public Map<String, Object> delete(String entityName, long id, LoggedInUser user) {
        EntityDefinition definition = registry.require(entityName);
        requireWrite(user, entityName);
        jdbcTemplate.update("DELETE FROM " + definition.table() + " WHERE id=?", id);
        mqtt.publishEntityEvent("DELETED", entityName, id, user.username());
        return Map.of("id", id, "success", true);
    }

    private List<Object> values(EntityDefinition definition, Map<String, Object> payload, boolean update) {
        List<Object> values = new ArrayList<>();
        for (FieldDefinition field : definition.fields()) {
            Object value = normalize(field, payload.get(field.name()), update);
            if (field.required() && value == null) {
                throw new IllegalArgumentException(field.label() + "不能为空");
            }
            values.add(value);
        }
        return values;
    }

    private Object normalize(FieldDefinition field, Object raw, boolean update) {
        if (raw == null || raw.toString().isBlank()) {
            return null;
        }
        String value = raw.toString().trim();
        if ("password_hash".equals(field.name())) {
            if (update && "********".equals(value)) {
                return null;
            }
            return HashUtil.sha256(value);
        }
        if ("number".equals(field.type())) {
            return value.contains(".") ? new java.math.BigDecimal(value) : Long.valueOf(value);
        }
        return value;
    }

    private static List<String> fieldNames(EntityDefinition definition) {
        return definition.fields().stream().map(FieldDefinition::name).toList();
    }

    private void requireWrite(LoggedInUser user, String entityName) {
        Role role = user.role();
        boolean allowed = role == Role.ADMIN
                || (role == Role.ACADEMIC && !"users".equals(entityName))
                || (role == Role.TEACHER &&
                    ("enrollments".equals(entityName) || "course_teachers".equals(entityName)));
        if (!allowed) {
            throw new ResponseStatusException(FORBIDDEN, "当前角色没有修改该模块的权限");
        }
    }
}
