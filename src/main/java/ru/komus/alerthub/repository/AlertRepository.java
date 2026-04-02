package ru.komus.alerthub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.komus.alerthub.model.Alert;

import java.util.Optional;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    Optional<Alert> findByFingerprint(String fingerprint);
}