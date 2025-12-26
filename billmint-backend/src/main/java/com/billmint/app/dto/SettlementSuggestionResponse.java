package com.billmint.app.dto;

import java.math.BigDecimal;

public class SettlementSuggestionResponse {
    private String fromUserId;
    private String toUserId;
    private BigDecimal amount;

    public SettlementSuggestionResponse(String fromUserId, String toUserId, BigDecimal amount) {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
    }

    public String getFromUserId() { return fromUserId; }
    public String getToUserId() { return toUserId; }
    public BigDecimal getAmount() { return amount; }
}
