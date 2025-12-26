package com.billmint.app.dto;

import com.billmint.app.model.Expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class ExpenseResponse {

    private String id;
    private String groupId;
    private BigDecimal amount;
    private String paidByUserId;
    private List<String> participantUserIds;
    private String description;
    private Instant createdAt;

    public static ExpenseResponse from(Expense expense) {
        ExpenseResponse expenseResponse = new ExpenseResponse();
        expenseResponse.id = expense.getId();
        expenseResponse.groupId = expense.getGroupId();
        expenseResponse.amount = expense.getAmount();
        expenseResponse.paidByUserId = expense.getPaidByUserId();
        expenseResponse.participantUserIds = expense.getParticipantUserIds();
        expenseResponse.description = expense.getDescription();
        expenseResponse.createdAt = expense.getCreatedAt();
        return expenseResponse;
    }

    public String getId() { return id; }
    public String getGroupId() { return groupId; }
    public BigDecimal getAmount() { return amount; }
    public String getPaidByUserId() { return paidByUserId; }
    public List<String> getParticipantUserIds() { return participantUserIds; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
}
