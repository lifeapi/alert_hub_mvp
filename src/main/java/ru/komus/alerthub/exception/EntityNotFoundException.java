package ru.komus.alerthub.exception;

public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String entityType, Object id) {
        super(String.format("Сущность %s с идентификатором %s не найдена", entityType, id));
    }
}
