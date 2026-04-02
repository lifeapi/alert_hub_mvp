package ru.komus.alerthub.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ru.komus.alerthub.dto.prometeus.PrometheusNotificationDto;
import ru.komus.alerthub.service.PrometheusAlertService;

@Slf4j
@RestController
@RequestMapping("/alertmanager")
@RequiredArgsConstructor
public class PrometheusWebhookController {

    private final PrometheusAlertService prometheusAlertService;

    @PostMapping("/webhook")
    public ResponseEntity<String> receivePrometheusAlert(@RequestBody PrometheusNotificationDto notification) {
        log.info("Получено уведомление от Prometheus: receiver={}, status={}, количество алертов={}",
                notification.getReceiver(),
                notification.getStatus(),
                notification.getAlerts() != null ? notification.getAlerts().size() : 0);

        try {
            prometheusAlertService.processNotification(notification);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            log.error("Ошибка при обработке уведомления от Prometheus", e);
            return ResponseEntity.internalServerError().body("Ошибка обработки");
        }
    }



    @PostMapping("/webhook1")
    public ResponseEntity<String> receivePrometheusAlert1(@RequestBody Object notification) {
        log.info("Получено уведомление от Prometheus: {}", notification.toString());
        return ResponseEntity.ok("OK");
    }
}