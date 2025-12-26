package com.billmint.app.model;

import java.time.Instant;

public class AuditLog {

    private final String id;
    private final String entityType;
    private final String entityId;
    private final String action;
    private final String changedByUserId;
    private final String fieldName;
    private final String oldValue;
    private final String newValue;
    private final Instant timestamp;

    public AuditLog(String id,
                    String entityType,
                    String entityId,
                    String action,
                    String changedByUserId,
                    String fieldName,
                    String oldValue,
                    String newValue,
                    Instant timestamp) {
        this.id = id;
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.changedByUserId = changedByUserId;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.timestamp = timestamp != null ? timestamp : Instant.now();
    }

    public String getId() { return id; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getAction() { return action; }
    public String getChangedByUserId() { return changedByUserId; }
    public String getFieldName() { return fieldName; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public Instant getTimestamp() { return timestamp; }
}
