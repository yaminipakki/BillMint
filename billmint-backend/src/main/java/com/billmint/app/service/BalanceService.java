package com.billmint.app.service;

import com.billmint.app.exception.NotFoundException;
import com.billmint.app.model.Expense;
import com.billmint.app.model.Group;
import com.billmint.app.repository.ExpenseRepository;
import com.billmint.app.repository.GroupRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class BalanceService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final GroupRepository groupRepository;
    private final ExpenseRepository expenseRepository;

    public BalanceService(GroupRepository groupRepository, ExpenseRepository expenseRepository) {
        this.groupRepository = groupRepository;
        this.expenseRepository = expenseRepository;
    }

    public Map<String, BigDecimal> calculateNetBalances(String groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found: " + groupId));

        Map<String, BigDecimal> balances = new HashMap<>();
        for (String memberId : group.getMemberUserIds()) {
            balances.put(memberId, BigDecimal.ZERO.setScale(SCALE, ROUNDING));
        }

        List<Expense> expenses = expenseRepository.findByGroupId(groupId);

        for (Expense e : expenses) {
            int n = e.getParticipantUserIds().size();
            BigDecimal share = e.getAmount().divide(BigDecimal.valueOf(n), SCALE, ROUNDING);

            String payer = e.getPaidByUserId();
            balances.putIfAbsent(payer, BigDecimal.ZERO.setScale(SCALE, ROUNDING));
            balances.put(payer, balances.get(payer).add(e.getAmount()).setScale(SCALE, ROUNDING));

            for (String participant : e.getParticipantUserIds()) {
                balances.putIfAbsent(participant, BigDecimal.ZERO.setScale(SCALE, ROUNDING));
                balances.put(participant, balances.get(participant).subtract(share).setScale(SCALE, ROUNDING));
            }

            BigDecimal remainder = e.getAmount()
                    .subtract(share.multiply(BigDecimal.valueOf(n)))
                    .setScale(SCALE, ROUNDING);

            if (remainder.compareTo(BigDecimal.ZERO) != 0) {
                balances.put(payer, balances.get(payer).subtract(remainder).setScale(SCALE, ROUNDING));
            }
        }

        for (Map.Entry<String, BigDecimal> entry : balances.entrySet()) {
            entry.setValue(entry.getValue().setScale(SCALE, ROUNDING));
        }

        return balances;
    }

    public List<Map.Entry<String, BigDecimal>> calculateSortedBalances(String groupId) {
        Map<String, BigDecimal> balances = calculateNetBalances(groupId);
        List<Map.Entry<String, BigDecimal>> list = new ArrayList<>(balances.entrySet());
        list.sort(Comparator.comparing(Map.Entry::getKey));
        return list;
    }
}
