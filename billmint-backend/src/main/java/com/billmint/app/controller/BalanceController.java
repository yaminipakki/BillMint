package com.billmint.app.controller;

import com.billmint.app.dto.BalanceResponse;
import com.billmint.app.dto.SettlementSuggestionResponse;
import com.billmint.app.service.BalanceService;
import com.billmint.app.service.SettlementService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups/{groupId}")
public class BalanceController {

    private final BalanceService balanceService;
    private final SettlementService settlementService;

    public BalanceController(BalanceService balanceService, SettlementService settlementService) {
        this.balanceService = balanceService;
        this.settlementService = settlementService;
    }

    @GetMapping("/balances")
    public List<BalanceResponse> balances(@PathVariable String groupId) {
        return balanceService.calculateSortedBalances(groupId).stream()
                .map(e -> new BalanceResponse(e.getKey(), e.getValue()))
                .toList();
    }

    @GetMapping("/settlements")
    public List<SettlementSuggestionResponse> settlements(@PathVariable String groupId) {
        Map<String, BigDecimal> balances = balanceService.calculateNetBalances(groupId);
        return settlementService.suggestSettlements(balances);
    }
}
