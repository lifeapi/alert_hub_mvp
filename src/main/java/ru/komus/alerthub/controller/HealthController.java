package ru.komus.alerthub.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Slf4j
public class HealthController {

    private final DataSource dataSource;

    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();

        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        response.put("application", "alert-hub");
        response.put("version", "1.0.0");

        // Database health check
        Map<String, Object> database = new HashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            database.put("status", "UP");
            database.put("database", connection.getMetaData().getDatabaseProductName());
            database.put("validConnection", connection.isValid(1));
            log.info("Database health check: OK");
        } catch (Exception e) {
            database.put("status", "DOWN");
            database.put("error", e.getMessage());
            log.error("Database health check failed: {}", e.getMessage());
        }
        response.put("database", database);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> readinessCheck() {
        Map<String, Object> response = new HashMap<>();

        boolean isReady = true;
        String status = "UP";

        // Check database connectivity
        try (Connection connection = dataSource.getConnection()) {
            if (!connection.isValid(1)) {
                isReady = false;
                status = "DOWN";
            }
        } catch (Exception e) {
            isReady = false;
            status = "DOWN";
            log.error("Readiness check failed: {}", e.getMessage());
        }

        response.put("status", status);
        response.put("ready", isReady);
        response.put("timestamp", LocalDateTime.now());

        return isReady ? ResponseEntity.ok(response) : ResponseEntity.status(503).body(response);
    }

    @GetMapping("/live")
    public ResponseEntity<Map<String, Object>> livenessCheck() {
        Map<String, Object> response = new HashMap<>();

        response.put("status", "UP");
        response.put("alive", true);
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }
}