package com.wan.ems.service;

import com.wan.ems.security.Role;
import com.wan.ems.util.HashUtil;
import com.wan.ems.web.LoggedInUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AuthService {
    private final JdbcTemplate jdbcTemplate;

    public AuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<LoggedInUser> authenticate(String username, String password) {
        List<LoggedInUser> users = jdbcTemplate.query(
                "SELECT id, username, display_name, role FROM users " +
                        "WHERE username=? AND password_hash=? AND enabled=1",
                (rs, rowNum) -> new LoggedInUser(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("display_name"),
                        Role.valueOf(rs.getString("role"))),
                username, HashUtil.sha256(password));
        return users.stream().findFirst();
    }
}
