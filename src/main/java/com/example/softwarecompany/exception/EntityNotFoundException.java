package com.example.softwarecompany.exception;

public class EntityNotFoundException extends BusinessException {
    public EntityNotFoundException(String entityName, Object id) {
        super(entityName + " #" + id + " was not found");
    }
}
