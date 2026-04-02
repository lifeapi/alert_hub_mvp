package ru.komus.alerthub.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.komus.alerthub.enumeration.alert.AlertSourceType;

@Entity
@Table(name = "alert_sources")
@Data
@EqualsAndHashCode(of = {"id"})
public class AlertSource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private AlertSourceType type;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String host;
}
