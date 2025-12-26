package com.billmint.app.repository;

import com.billmint.app.model.AuditLog;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AuditLogRepository {

    private final Map<String, AuditLog> auditLogs = new ConcurrentHashMap<>();

    public AuditLog save(AuditLog auditLog) {
        auditLogs.put(auditLog.getId(), auditLog);
        return auditLog;
    }

    public List<AuditLog> findByEntityTypeAndEntityId(String entityType, String entityId) {
        return auditLogs.values().stream()
                .filter(log -> entityType.equals(log.getEntityType()) && entityId.equals(log.getEntityId()))
                .sorted(Comparator.comparing(AuditLog::getTimestamp))
                .toList();
    }

    public List<AuditLog> findAll() {
        return new ArrayList<>(auditLogs.values());
    }

    public void deleteAll() {
        auditLogs.clear();
    }
}
