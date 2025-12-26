package com.billmint.app.service;

import com.billmint.app.dto.SettlementSuggestionResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Task 6 - Simple Debt Simplification (Settle-Up Suggestions)
 *
 * Greedy algorithm:
 *  - Split into creditors (balance > 0) and debtors (balance < 0)
 *  - Match largest creditor with most-negative debtor, generate a transfer, adjust, repeat
 *
 * Determinism:
 *  - Tie-breakers on userId so unit tests are stable.
 */
@Service
public class SettlementService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public List<SettlementSuggestionResponse> suggestSettlements(Map<String, BigDecimal> netBalances) {
        List<UserBalance> creditors = new ArrayList<>();
        List<UserBalance> debtors = new ArrayList<>();

        for (Map.Entry<String, BigDecimal> e : netBalances.entrySet()) {
            BigDecimal bal = e.getValue().setScale(SCALE, ROUNDING);
            if (bal.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new UserBalance(e.getKey(), bal));
            } else if (bal.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new UserBalance(e.getKey(), bal));
            }
        }

        creditors.sort(Comparator.<UserBalance, BigDecimal>comparing(ub -> ub.balance).reversed()
                .thenComparing(ub -> ub.userId));
        debtors.sort(Comparator.<UserBalance, BigDecimal>comparing(ub -> ub.balance)
                .thenComparing(ub -> ub.userId));

        List<SettlementSuggestionResponse> suggestions = new ArrayList<>();
        int i = 0, j = 0;

        while (i < debtors.size() && j < creditors.size()) {
            UserBalance d = debtors.get(i);
            UserBalance c = creditors.get(j);

            BigDecimal debtorOwes = d.balance.abs();
            BigDecimal creditorIsOwed = c.balance;

            BigDecimal payAmount = debtorOwes.min(creditorIsOwed).setScale(SCALE, ROUNDING);

            if (payAmount.compareTo(BigDecimal.ZERO) > 0) {
                suggestions.add(new SettlementSuggestionResponse(d.userId, c.userId, payAmount));
            }

            d.balance = d.balance.add(payAmount).setScale(SCALE, ROUNDING);
            c.balance = c.balance.subtract(payAmount).setScale(SCALE, ROUNDING);

            if (d.balance.compareTo(BigDecimal.ZERO) == 0) i++;
            if (c.balance.compareTo(BigDecimal.ZERO) == 0) j++;
        }

        return suggestions;
    }

    private static class UserBalance {
        private final String userId;
        private BigDecimal balance;

        private UserBalance(String userId, BigDecimal balance) {
            this.userId = userId;
            this.balance = balance;
        }
    }
}
