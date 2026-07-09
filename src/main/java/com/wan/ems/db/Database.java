package com.wan.ems.db;

import com.wan.ems.config.DbConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class Database {
    private Database() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DbConfig.url(), DbConfig.user(), DbConfig.password());
    }

    public static boolean ping() {
        try (Connection connection = getConnection()) {
            return connection.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    public static int update(String sql, List<Object> values) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            return statement.executeUpdate();
        }
    }

    public static List<List<Object>> query(String sql, List<Object> values) throws SQLException {
        List<List<Object>> rows = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            try (ResultSet resultSet = statement.executeQuery()) {
                int count = resultSet.getMetaData().getColumnCount();
                while (resultSet.next()) {
                    List<Object> row = new ArrayList<>();
                    for (int i = 1; i <= count; i++) {
                        row.add(resultSet.getObject(i));
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    public static Object scalar(String sql) throws SQLException {
        List<List<Object>> rows = query(sql, new ArrayList<>());
        return rows.isEmpty() || rows.get(0).isEmpty() ? null : rows.get(0).get(0);
    }

    private static void bind(PreparedStatement statement, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            Object value = values.get(i);
            if (value == null || "".equals(value)) {
                statement.setNull(i + 1, Types.NULL);
            } else {
                statement.setObject(i + 1, value);
            }
        }
    }
}
