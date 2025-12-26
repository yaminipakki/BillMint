package com.billmint.app.controller;

import com.billmint.app.dto.ExpenseCreateRequest;
import com.billmint.app.dto.ExpenseResponse;
import com.billmint.app.dto.ExpenseUpdateRequest;
import com.billmint.app.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) { this.expenseService = expenseService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@PathVariable String groupId,
                                  @Valid @RequestBody ExpenseCreateRequest request) {
        return ExpenseResponse.from(expenseService.createExpense(groupId, request));
    }

    @GetMapping
    public List<ExpenseResponse> list(@PathVariable String groupId) {
        return expenseService.listExpenses(groupId).stream()
                .map(ExpenseResponse::from).toList();
    }

    @PatchMapping("/{expenseId}")
    public ExpenseResponse update(@PathVariable String groupId,
                                  @PathVariable String expenseId,
                                  @Valid @RequestBody ExpenseUpdateRequest request) {
        return ExpenseResponse.from(expenseService.updateExpense(groupId, expenseId, request));
    }

    @DeleteMapping("/{expenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String groupId,
                       @PathVariable String expenseId) {
        expenseService.deleteExpense(groupId, expenseId);
    }
}
