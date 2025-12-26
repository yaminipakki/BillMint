package com.billmint.app.controller;

import com.billmint.app.helper.AuthTestHelper;
import com.billmint.app.repository.ExpenseRepository;
import com.billmint.app.repository.GroupRepository;
import com.billmint.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BalanceAndSettlementControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private GroupRepository groupRepository;
    @Autowired private ExpenseRepository expenseRepository;

    private String token;
    private String userId1;
    private String userId2;
    private String userId3;

    @BeforeEach
    void reset() throws Exception {
        expenseRepository.deleteAll();
        groupRepository.deleteAll();
        userRepository.deleteAll();

        AuthTestHelper.RegisteredUser user1 = AuthTestHelper.registerUser(mockMvc, "Asha", "asha@example.com", "password123");
        AuthTestHelper.RegisteredUser user2 = AuthTestHelper.registerUser(mockMvc, "Rahul", "rahul@example.com", "password123");
        AuthTestHelper.RegisteredUser user3 = AuthTestHelper.registerUser(mockMvc, "Meera", "meera@example.com", "password123");

        this.token = user1.token;
        this.userId1 = user1.userId;
        this.userId2 = user2.userId;
        this.userId3 = user3.userId;

        mockMvc.perform(post("/api/groups")
                        .header("Authorization", AuthTestHelper.getAuthHeader(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"g1\",\"name\":\"Trip\"}"))
                .andExpect(status().isCreated());

        String membersJson = String.format("{\"userIds\":[\"%s\",\"%s\",\"%s\"]}", userId1, userId2, userId3);
        mockMvc.perform(post("/api/groups/g1/members")
                        .header("Authorization", AuthTestHelper.getAuthHeader(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(membersJson))
                .andExpect(status().isOk());
    }

    @Test
    void balances_singleExpense_equalSplit_expectedNetBalances() throws Exception {
        String expense = String.format("{\"amount\":90,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\",\"%s\"],\"description\":\"Dinner\"}", userId1, userId1, userId2, userId3);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(expense))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/groups/g1/balances")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.userId == '" + userId1 + "')].balance", contains(60.00)))
                .andExpect(jsonPath("$[?(@.userId == '" + userId2 + "')].balance", contains(-30.00)))
                .andExpect(jsonPath("$[?(@.userId == '" + userId3 + "')].balance", contains(-30.00)));
    }

    @Test
    void balances_multipleExpenses_differentPayers_expectedBalances() throws Exception {
        String e1 = String.format("{\"amount\":90,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\",\"%s\"]}", userId1, userId1, userId2, userId3);
        String e2 = String.format("{\"amount\":30,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\",\"%s\"]}", userId2, userId1, userId2, userId3);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(e1))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(e2))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/groups/g1/balances")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.userId == '" + userId1 + "')].balance", contains(50.00)))
                .andExpect(jsonPath("$[?(@.userId == '" + userId2 + "')].balance", contains(-10.00)))
                .andExpect(jsonPath("$[?(@.userId == '" + userId3 + "')].balance", contains(-40.00)));
    }

    @Test
    void settlements_whenBalancesExist_returnsSuggestions() throws Exception {
        String expense = String.format("{\"amount\":90,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\",\"%s\"],\"description\":\"Dinner\"}", userId1, userId1, userId2, userId3);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(expense))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/groups/g1/settlements")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[?(@.fromUserId == '" + userId2 + "' && @.toUserId == '" + userId1 + "')].amount", contains(30.00)))
                .andExpect(jsonPath("$[?(@.fromUserId == '" + userId3 + "' && @.toUserId == '" + userId1 + "')].amount", contains(30.00)));
    }

    @Test
    void settlements_whenEveryoneBalanced_returnsEmpty() throws Exception {
        mockMvc.perform(get("/api/groups/g1/settlements")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void balances_groupNotFound_returns404() throws Exception {
        mockMvc.perform(get("/api/groups/nope/balances")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    void settlements_groupNotFound_returns404() throws Exception {
        mockMvc.perform(get("/api/groups/nope/settlements")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }
}
