package com.billmint.app.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expense {

    private final String id;
    private final String groupId;
    private BigDecimal amount;
    private String paidByUserId;
    private final List<String> participantUserIds = new ArrayList<>();
    private String description;
    private final Instant createdAt;
    private Instant deletedAt;

    public Expense(String id,
                   String groupId,
                   BigDecimal amount,
                   String paidByUserId,
                   List<String> participantUserIds,
                   String description,
                   Instant createdAt) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (groupId == null || groupId.isBlank()) throw new IllegalArgumentException("groupId must not be blank");
        if (paidByUserId == null || paidByUserId.isBlank()) throw new IllegalArgumentException("paidByUserId must not be blank");
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");
        if (participantUserIds == null || participantUserIds.isEmpty()) throw new IllegalArgumentException("participantUserIds must not be empty");

        this.id = id;
        this.groupId = groupId;
        this.amount = amount;
        this.paidByUserId = paidByUserId;
        this.participantUserIds.addAll(participantUserIds);
        this.description = description;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.deletedAt = null;
    }

    public String getId() { return id; }
    public String getGroupId() { return groupId; }
    public BigDecimal getAmount() { return amount; }
    public String getPaidByUserId() { return paidByUserId; }
    public List<String> getParticipantUserIds() { return Collections.unmodifiableList(participantUserIds); }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDeletedAt() { return deletedAt; }

    public void setAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("amount must be positive");
        this.amount = amount;
    }

    public void setPaidByUserId(String paidByUserId) {
        if (paidByUserId == null || paidByUserId.isBlank()) throw new IllegalArgumentException("paidByUserId must not be blank");
        this.paidByUserId = paidByUserId;
    }

    public void setParticipantUserIds(List<String> participantUserIds) {
        if (participantUserIds == null || participantUserIds.isEmpty()) throw new IllegalArgumentException("participantUserIds must not be empty");
        this.participantUserIds.clear();
        this.participantUserIds.addAll(participantUserIds);
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
