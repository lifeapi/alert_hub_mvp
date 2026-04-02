package ru.komus.alerthub.dto.prometeus;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class PrometheusNotificationDto {

    @JsonProperty("receiver")
    private String receiver;

    @JsonProperty("status")
    private String status; // "firing" или "resolved"

    @JsonProperty("alerts")
    private List<PrometheusAlertDto> alerts;

    @JsonProperty("groupLabels")
    private Object groupLabels;

    @JsonProperty("commonLabels")
    private Object commonLabels;

    @JsonProperty("commonAnnotations")
    private Object commonAnnotations;

    @JsonProperty("externalURL")
    private String externalURL;

    @JsonProperty("version")
    private String version;

    @JsonProperty("groupKey")
    private String groupKey;

    @JsonProperty("truncatedAlerts")
    private Integer truncatedAlerts;
}