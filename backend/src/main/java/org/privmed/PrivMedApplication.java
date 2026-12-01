package org.privmed;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class PrivMedApplication {
    public static void main(String[] args) {
        SpringApplication.run(PrivMedApplication.class, args);
    }
}

@RestController
class HealthController {
    private final JdbcTemplate database;
    private final URI aiHealth;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2)).build();

    HealthController(JdbcTemplate database, @Value("${AI_BASE_URL:http://127.0.0.1:8000}") String aiBaseUrl) {
        this.database = database;
        this.aiHealth = URI.create(aiBaseUrl).resolve("/internal/v1/health");
    }

    @GetMapping("/api/v1/health")
    ResponseEntity<Map<String, Object>> health() {
        boolean ready = false;
        try {
            database.queryForObject("SELECT count(*) FROM sys_role", Long.class);
            var request = HttpRequest.newBuilder(aiHealth).timeout(Duration.ofSeconds(2)).GET().build();
            ready = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (java.io.IOException | org.springframework.dao.DataAccessException unavailable) {
            // Dependency details stay behind the public endpoint.
        }
        return ResponseEntity.status(ready ? 200 : 503).body(Map.of(
                "code", ready ? "OK" : "SERVICE_UNAVAILABLE",
                "message", ready ? "success" : "Dependency unavailable",
                "data", Map.of("status", ready ? "UP" : "DOWN"),
                "requestId", UUID.randomUUID().toString()));
    }
}
