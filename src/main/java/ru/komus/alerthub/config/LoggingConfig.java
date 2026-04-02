package ru.komus.alerthub.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@Slf4j
public class LoggingConfig {

    @Value("${logging.log-dir:logs}")
    private String logDirectory;

    @PostConstruct
    public void createLogDirectory() {
        try {
            Path logPath = Paths.get(logDirectory);
            if (!Files.exists(logPath)) {
                Files.createDirectories(logPath);
                log.info("Создана директория для логов: {}", logPath.toAbsolutePath());
            } else {
                log.info("Директория для логов уже существует: {}", logPath.toAbsolutePath());
            }
        } catch (Exception e) {
            log.error("Ошибка при создании директории для логов: {}", e.getMessage(), e);
        }
    }
}