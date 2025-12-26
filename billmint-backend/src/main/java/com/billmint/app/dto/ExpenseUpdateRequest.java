package com.billmint.app.dto;

import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public class ExpenseUpdateRequest {

    @Positive
    private BigDecimal amount;

    private String description;

    private List<String> participantUserIds;

    public ExpenseUpdateRequest() {}

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getParticipantUserIds() { return participantUserIds; }
    public void setParticipantUserIds(List<String> participantUserIds) { this.participantUserIds = participantUserIds; }
}
