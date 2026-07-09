package com.wan.ems.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    private final JdbcTemplate jdbcTemplate;

    public DashboardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> overview() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("counts", Map.of(
                "colleges", count("colleges"),
                "majors", count("majors"),
                "teachers", count("teachers"),
                "students", count("students"),
                "courses", count("courses")));
        result.put("averageScore", jdbcTemplate.queryForObject(
                "SELECT COALESCE(ROUND(AVG(score),1),0) FROM enrollments WHERE score IS NOT NULL",
                Double.class));
        result.put("passRate", jdbcTemplate.queryForObject(
                "SELECT COALESCE(ROUND(100*SUM(score>=60)/NULLIF(COUNT(score),0),1),0) " +
                        "FROM enrollments WHERE score IS NOT NULL", Double.class));
        List<Map<String, Object>> courseScores = jdbcTemplate.queryForList(
                "SELECT c.name, ROUND(AVG(e.score),1) average_score " +
                        "FROM courses c JOIN enrollments e ON c.id=e.course_id " +
                        "WHERE e.score IS NOT NULL GROUP BY c.id,c.name " +
                        "ORDER BY average_score DESC LIMIT 10");
        result.put("courseScores", courseScores);
        return result;
    }

    private long count(String table) {
        Long value = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return value == null ? 0 : value;
    }
}
