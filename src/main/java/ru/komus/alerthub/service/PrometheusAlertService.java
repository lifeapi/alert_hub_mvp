package ru.komus.alerthub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.komus.alerthub.dto.prometeus.PrometheusAlertDto;
import ru.komus.alerthub.dto.prometeus.PrometheusNotificationDto;
import ru.komus.alerthub.enumeration.alert.AlertSourceType;
import ru.komus.alerthub.mapper.PrometheusAlertMapper;
import ru.komus.alerthub.model.Alert;
import ru.komus.alerthub.model.AlertSource;
import ru.komus.alerthub.repository.AlertRepository;
import ru.komus.alerthub.repository.AlertSourceRepository;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrometheusAlertService {

    private final AlertRepository alertRepository;
    private final AlertSourceRepository alertSourceRepository;
    private final PrometheusAlertMapper prometheusAlertMapper;

    @Transactional
    public void processNotification(PrometheusNotificationDto notification) {
        log.info("Обработка уведомления от {} с {} алертами", AlertSourceType.PROMETHEUS,
                notification.getAlerts() != null ? notification.getAlerts().size() : 0);

        if (notification.getAlerts() == null || notification.getAlerts().isEmpty()) {
            log.warn("Получено пустое уведомление без алертов");
            return;
        }
        AlertSource prometheusSource = getPrometheusSource();
        for (PrometheusAlertDto alertDto : notification.getAlerts()) {
            try {
                processAlert(alertDto, prometheusSource);
            } catch (Exception e) {
                log.error("Ошибка при обработке алерта с fingerprint: {}",
                        alertDto.getFingerprint(), e);
            }
        }
    }

    private AlertSource getPrometheusSource() {
        return alertSourceRepository.findByType(AlertSourceType.PROMETHEUS).getFirst();
    }

    private void processAlert(PrometheusAlertDto alertDto, AlertSource source) {
        Optional<Alert> existingAlert;
        if (alertDto.getFingerprint() == null) {
            existingAlert = Optional.empty();
        } else {
            existingAlert = alertRepository.findByFingerprint(alertDto.getFingerprint());
        }
        if (existingAlert.isPresent()) {
            Alert alert = existingAlert.get();
            prometheusAlertMapper.updateAlert(alert, alertDto);
            alertRepository.save(alert);
            log.debug("Обновлен существующий алерт: {}", alert.getId());
        } else {
            Alert newAlert = prometheusAlertMapper.toAlert(alertDto);
            newAlert.setSource(source);
            if (newAlert.getCreatedAt() == null) {
                newAlert.setCreatedAt(LocalDateTime.now());
            }
            if (alertDto.getLabels() != null) {
                newAlert.setInstance(alertDto.getLabels().get("instance"));
            }
            alertRepository.save(newAlert);
            log.debug("Создан новый алерт: {} (fingerprint: {})",
                    newAlert.getTitle(), newAlert.getFingerprint());
        }
    }
}