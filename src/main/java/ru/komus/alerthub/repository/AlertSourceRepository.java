package ru.komus.alerthub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.komus.alerthub.enumeration.alert.AlertSourceType;
import ru.komus.alerthub.model.AlertSource;

import java.util.List;

public interface AlertSourceRepository extends JpaRepository<AlertSource, Long> {

    List<AlertSource> findByType(AlertSourceType type);
}