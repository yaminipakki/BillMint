package com.billmint.app.repository;

import com.billmint.app.model.Expense;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ExpenseRepository {

    private final Map<String, List<Expense>> expensesByGroupId = new ConcurrentHashMap<>();

    public Expense save(Expense expense) {
        expensesByGroupId.computeIfAbsent(expense.getGroupId(), k -> new ArrayList<>()).add(expense);
        return expense;
    }

    public Optional<Expense> findById(String groupId, String expenseId) {
        return expensesByGroupId.getOrDefault(groupId, Collections.emptyList())
                .stream()
                .filter(e -> e.getId().equals(expenseId))
                .findFirst();
    }

    public List<Expense> findByGroupId(String groupId) {
        return new ArrayList<>(expensesByGroupId.getOrDefault(groupId, Collections.emptyList()));
    }

    public void deleteAll() {
        expensesByGroupId.clear();
    }
}
