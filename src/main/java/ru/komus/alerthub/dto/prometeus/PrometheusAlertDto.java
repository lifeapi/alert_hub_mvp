package ru.komus.alerthub.dto.prometeus;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.Map;

@Data
public class PrometheusAlertDto {

    @JsonProperty("labels")
    private Map<String, String> labels;

    @JsonProperty("annotations")
    private Map<String, String> annotations;

    @JsonProperty("startsAt")
    private OffsetDateTime startsAt;

    @JsonProperty("endsAt")
    private OffsetDateTime endsAt;

    @JsonProperty("generatorURL")
    private String generatorURL;

    @JsonProperty("fingerprint")
    private String fingerprint;

    @JsonProperty("status")
    private String status; // "firing" или "resolved"
}