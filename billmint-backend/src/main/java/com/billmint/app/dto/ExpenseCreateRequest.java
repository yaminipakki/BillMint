package com.billmint.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public class ExpenseCreateRequest {

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    private String paidByUserId;

    @NotEmpty
    private List<@NotBlank String> participantUserIds;

    private String description;

    public ExpenseCreateRequest() {}

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaidByUserId() { return paidByUserId; }
    public void setPaidByUserId(String paidByUserId) { this.paidByUserId = paidByUserId; }

    public List<String> getParticipantUserIds() { return participantUserIds; }
    public void setParticipantUserIds(List<String> participantUserIds) { this.participantUserIds = participantUserIds; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
