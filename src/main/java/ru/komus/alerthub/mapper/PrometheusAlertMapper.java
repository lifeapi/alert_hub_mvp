
package ru.komus.alerthub.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.*;
import ru.komus.alerthub.dto.prometeus.PrometheusAlertDto;
import ru.komus.alerthub.enumeration.alert.Severity;
import ru.komus.alerthub.enumeration.alert.Status;
import ru.komus.alerthub.model.Alert;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import static ru.komus.alerthub.util.Utils.truncate;


@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PrometheusAlertMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", source = "alertDto", qualifiedByName = "extractAlertName")
    @Mapping(target = "description", source = "alertDto", qualifiedByName = "extractDescription")
    @Mapping(target = "severity", source = "alertDto", qualifiedByName = "mapSeverity")
    @Mapping(target = "status", source = "alertDto", qualifiedByName = "mapStatus")
    @Mapping(target = "fingerprint", source = "fingerprint", qualifiedByName = "extractFingerprint")
    @Mapping(target = "generatorUrl", source = "generatorURL", qualifiedByName = "extractGeneratorURL")
    @Mapping(target = "instance", source = "alertDto", qualifiedByName = "extractInstance")
    @Mapping(target = "createdAt", source = "startsAt", qualifiedByName = "mapToLocalDateTime")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "resolvedAt", source = "endsAt", qualifiedByName = "mapToLocalDateTime")
    @Mapping(target = "rawData", source = "alertDto", qualifiedByName = "toJsonString")
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "assignedTo", ignore = true)
    Alert toAlert(PrometheusAlertDto alertDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "title", ignore = true)
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "severity", ignore = true)
    @Mapping(target = "fingerprint", ignore = true)
    @Mapping(target = "generatorUrl", ignore = true)
    @Mapping(target = "instance", ignore = true)
    @Mapping(target = "source", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "assignedTo", ignore = true)
    @Mapping(target = "status", source = "alertDto", qualifiedByName = "mapStatus")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "resolvedAt", source = "alertDto.endsAt", qualifiedByName = "mapToLocalDateTime")
    @Mapping(target = "rawData", source = "alertDto", qualifiedByName = "toJsonString")
    void updateAlert(@MappingTarget Alert existingAlert, PrometheusAlertDto alertDto);

    @Named("extractAlertName")
    default String extractAlertName(PrometheusAlertDto alertDto) {
        if (alertDto.getLabels() != null && alertDto.getLabels().containsKey("alertname")) {
            return truncate(alertDto.getLabels().get("alertname"), 255);
        }
        return "Unknown Alert";
    }

    @Named("extractDescription")
    default String extractDescription(PrometheusAlertDto alertDto) {
        if (alertDto.getAnnotations() != null) {
            String description = alertDto.getAnnotations().get("description");
            if (description != null) {
                return description;
            }
            String summary = alertDto.getAnnotations().get("summary");
            if (summary != null) {
                return summary;
            }
        }
        return null;
    }

    @Named("extractFingerprint")
    default String extractFingerprint(String fingerprint) {
        return truncate(fingerprint, 255);
    }

    @Named("extractGeneratorURL")
    default String extractGeneratorURL(String generatorURL) {
        return truncate(generatorURL, 1024);
    }

    @Named("extractInstance")
    default String extractInstance(PrometheusAlertDto alertDto) {
        if (alertDto.getLabels() != null) {
            return truncate(alertDto.getLabels().get("instance"), 255);
        }
        return null;
    }

    @Named("mapSeverity")
    default Severity mapSeverity(PrometheusAlertDto alertDto) {
        if (alertDto.getLabels() != null && alertDto.getLabels().containsKey("severity")) {
            String severityStr = alertDto.getLabels().get("severity").toLowerCase();
            try {
                return switch (severityStr) {
                    case "critical" -> Severity.CRITICAL;
                    case "high" -> Severity.HIGH;
                    case "medium" -> Severity.MEDIUM;
                    case "low" -> Severity.LOW;
                    case "info" -> Severity.INFO;
                    default -> Severity.INFO;
                };
            } catch (Exception e) {
                return Severity.INFO;
            }
        }
        return Severity.INFO;
    }

    @Named("mapStatus")
    default Status mapStatus(PrometheusAlertDto alertDto) {
        String status = alertDto.getStatus();
        if ("firing".equals(status)) {
            return Status.OPEN;
        } else if ("resolved".equals(status)) {
            return Status.RESOLVED;
        }
        return Status.OPEN;
    }

    @Named("mapToLocalDateTime")
    default LocalDateTime mapToLocalDateTime(OffsetDateTime offsetDateTime) {
        return offsetDateTime != null ? offsetDateTime.toLocalDateTime() : null;
    }

    @Named("toJsonString")
    default String toJsonString(PrometheusAlertDto alertDto) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.findAndRegisterModules(); // Для поддержки Java 8 Time API
            return objectMapper.writeValueAsString(alertDto);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}