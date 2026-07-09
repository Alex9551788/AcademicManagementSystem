package com.wan.ems.web;

import com.wan.ems.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpSession session) {
        return authService.authenticate(request.username(), request.password())
                .<ResponseEntity<?>>map(user -> {
                    session.setAttribute(AuthInterceptor.SESSION_USER, user);
                    return ResponseEntity.ok(user);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "用户名、密码错误或账号已停用")));
    }

    @GetMapping("/me")
    public LoggedInUser current(HttpSession session) {
        return (LoggedInUser) session.getAttribute(AuthInterceptor.SESSION_USER);
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        return Map.of("success", true);
    }

    public record LoginRequest(String username, String password) {
    }
}
