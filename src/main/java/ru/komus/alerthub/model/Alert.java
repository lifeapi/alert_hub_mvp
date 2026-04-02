package ru.komus.alerthub.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.komus.alerthub.enumeration.alert.Severity;
import ru.komus.alerthub.enumeration.alert.Status;

import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Data
@EqualsAndHashCode(of = {"id"})
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated
    @Column(nullable = false)
    private Severity severity;

    @Enumerated
    @Column(nullable = false)
    private Status status = Status.OPEN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private AlertSource source;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Column(unique = true)
    private String fingerprint;

    @Column(name = "generator_url")
    private String generatorUrl;

    @Column
    private String instance;

    @Column(columnDefinition = "TEXT",name = "raw_data")
    private String rawData;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}