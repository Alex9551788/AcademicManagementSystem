package com.wan.ems.network;

import com.wan.ems.service.DashboardService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class TcpCommandServer implements SmartLifecycle {
    private final boolean enabled;
    private final int port;
    private final DashboardService dashboardService;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "academic-tcp-worker");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean running;
    private volatile ServerSocket serverSocket;

    public TcpCommandServer(
            @Value("${app.tcp.enabled:true}") boolean enabled,
            @Value("${app.tcp.port:9090}") int port,
            DashboardService dashboardService,
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {
        this.enabled = enabled;
        this.port = port;
        this.dashboardService = dashboardService;
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void start() {
        if (!enabled || running) {
            return;
        }
        running = true;
        executor.submit(() -> {
            try (ServerSocket socket = new ServerSocket(port)) {
                serverSocket = socket;
                while (running) {
                    Socket client = socket.accept();
                    executor.submit(() -> handle(client));
                }
            } catch (IOException e) {
                if (running) {
                    System.err.println("TCP 服务异常：" + e.getMessage());
                }
            } finally {
                running = false;
            }
        });
    }

    private void handle(Socket socket) {
        try (socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            writer.println("ACADEMIC-TCP/1.0 READY; commands: PING, STATS, STUDENT <学号>, HELP, QUIT");
            String line;
            while ((line = reader.readLine()) != null) {
                String command = line.replace("\uFEFF", "").trim();
                if ("QUIT".equalsIgnoreCase(command)) {
                    writer.println("BYE");
                    break;
                }
                writer.println(execute(command));
            }
        } catch (IOException ignored) {
        }
    }

    private String execute(String command) {
        try {
            if ("PING".equalsIgnoreCase(command)) {
                return "PONG";
            }
            if ("STATS".equalsIgnoreCase(command)) {
                return objectMapper.writeValueAsString(dashboardService.overview());
            }
            if (command.toUpperCase().startsWith("STUDENT ")) {
                String studentNo = command.substring(8).trim();
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                        "SELECT s.student_no,s.name,s.gender,m.name major_name,c.name class_name " +
                                "FROM students s JOIN majors m ON s.major_id=m.id " +
                                "JOIN classes c ON s.class_id=c.id WHERE s.student_no=?", studentNo);
                return rows.isEmpty() ? "{\"message\":\"未找到学生\"}"
                        : objectMapper.writeValueAsString(rows.get(0));
            }
            if ("HELP".equalsIgnoreCase(command)) {
                return "PING | STATS | STUDENT <学号> | QUIT";
            }
            return "ERROR unknown command";
        } catch (Exception e) {
            return "ERROR " + e.getMessage();
        }
    }

    @Override
    public void stop() {
        running = false;
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
        executor.shutdownNow();
    }

    @Override public boolean isRunning() { return running; }
    @Override public boolean isAutoStartup() { return true; }
    @Override public int getPhase() { return Integer.MAX_VALUE; }
}
