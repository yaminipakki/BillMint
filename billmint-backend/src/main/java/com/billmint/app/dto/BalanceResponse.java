package com.billmint.app.dto;

import java.math.BigDecimal;

public class BalanceResponse {
    private String userId;
    private BigDecimal balance;

    public BalanceResponse(String userId, BigDecimal balance) {
        this.userId = userId;
        this.balance = balance;
    }

    public String getUserId() { return userId; }
    public BigDecimal getBalance() { return balance; }
}
