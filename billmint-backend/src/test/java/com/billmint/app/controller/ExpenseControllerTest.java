package com.billmint.app.controller;

import com.billmint.app.helper.AuthTestHelper;
import com.billmint.app.model.User;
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
class ExpenseControllerTest {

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

        // Create group and add members via API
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
    void createExpense_success_returns201() throws Exception {
        String body = String.format("{\"amount\":120.50,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\",\"%s\"],\"description\":\"Dinner\"}", userId1, userId1, userId2, userId3);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", not(emptyOrNullString())))
                .andExpect(jsonPath("$.groupId", is("g1")))
                .andExpect(jsonPath("$.amount", is(120.50)))
                .andExpect(jsonPath("$.paidByUserId", is(userId1)))
                .andExpect(jsonPath("$.participantUserIds", containsInAnyOrder(userId1, userId2, userId3)));
    }

    @Test
    void listExpenses_returnsCreatedExpenses() throws Exception {
        String body1 = String.format("{\"amount\":10,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"],\"description\":\"Snacks\"}", userId1, userId1, userId2);
        String body2 = String.format("{\"amount\":40,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\",\"%s\"],\"description\":\"Taxi\"}", userId2, userId1, userId2, userId3);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body1))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body2))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void createExpense_groupNotFound_returns404() throws Exception {
        String body = String.format("{\"amount\":10,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"]}", userId1, userId1, userId2);
        mockMvc.perform(post("/api/groups/nope/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    void createExpense_payerNotMember_returns400() throws Exception {
        // Create user but do NOT add to group
        AuthTestHelper.RegisteredUser outsider = AuthTestHelper.registerUser(mockMvc, "Outsider", "outsider@example.com", "password123");

        String body = String.format("{\"amount\":10,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"]}", outsider.userId, userId1, userId2);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("Payer must be a member")));
    }

    @Test
    void createExpense_participantNotMember_returns400() throws Exception {
        AuthTestHelper.RegisteredUser outsider = AuthTestHelper.registerUser(mockMvc, "Outsider", "outsider2@example.com", "password123");

        String body = String.format("{\"amount\":10,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"]}", userId1, userId1, outsider.userId);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("BAD_REQUEST")));
    }

    @Test
    void createExpense_amountMissing_returns400_validationError() throws Exception {
        String body = String.format("{\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"]}", userId1, userId1, userId2);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.details.fieldErrors.amount", not(emptyOrNullString())));
    }

    @Test
    void createExpense_malformedJson_returns400() throws Exception {
        String body = String.format("{\"amount\":10,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"", userId1, userId1, userId2);
        mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("MALFORMED_JSON")));
    }

    @Test
    void updateExpense_success_returns200() throws Exception {
        String createBody = String.format("{\"amount\":100,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"],\"description\":\"Original\"}", userId1, userId1, userId2);
        String createResponse = mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expenseId = createResponse.split("\"id\":\"")[1].split("\"")[0];

        String updateBody = String.format("{\"amount\":150.75,\"description\":\"Updated description\",\"participantUserIds\":[\"%s\",\"%s\",\"%s\"]}", userId1, userId2, userId3);
        mockMvc.perform(patch("/api/groups/g1/expenses/" + expenseId)
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(expenseId)))
                .andExpect(jsonPath("$.amount", is(150.75)))
                .andExpect(jsonPath("$.description", is("Updated description")))
                .andExpect(jsonPath("$.participantUserIds", containsInAnyOrder(userId1, userId2, userId3)));
    }

    @Test
    void updateExpense_partialUpdate_success() throws Exception {
        String createBody = String.format("{\"amount\":100,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"],\"description\":\"Original\"}", userId1, userId1, userId2);
        String createResponse = mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expenseId = createResponse.split("\"id\":\"")[1].split("\"")[0];

        String updateBody = "{\"amount\":200}";
        mockMvc.perform(patch("/api/groups/g1/expenses/" + expenseId)
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount", is(200)))
                .andExpect(jsonPath("$.description", is("Original")))
                .andExpect(jsonPath("$.participantUserIds", containsInAnyOrder(userId1, userId2)));
    }

    @Test
    void updateExpense_expenseNotFound_returns404() throws Exception {
        String updateBody = "{\"amount\":200}";
        mockMvc.perform(patch("/api/groups/g1/expenses/nonexistent")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    void updateExpense_deletedExpense_returns400() throws Exception {
        String createBody = String.format("{\"amount\":100,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"],\"description\":\"Test\"}", userId1, userId1, userId2);
        String createResponse = mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expenseId = createResponse.split("\"id\":\"")[1].split("\"")[0];

        mockMvc.perform(delete("/api/groups/g1/expenses/" + expenseId)
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNoContent());

        String updateBody = "{\"amount\":200}";
        mockMvc.perform(patch("/api/groups/g1/expenses/" + expenseId)
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("Cannot update a deleted expense")));
    }

    @Test
    void deleteExpense_success_returns204() throws Exception {
        String createBody = String.format("{\"amount\":100,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"],\"description\":\"Test\"}", userId1, userId1, userId2);
        String createResponse = mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expenseId = createResponse.split("\"id\":\"")[1].split("\"")[0];

        mockMvc.perform(delete("/api/groups/g1/expenses/" + expenseId)
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void deleteExpense_expenseNotFound_returns404() throws Exception {
        mockMvc.perform(delete("/api/groups/g1/expenses/nonexistent")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    void deleteExpense_alreadyDeleted_returns400() throws Exception {
        String createBody = String.format("{\"amount\":100,\"paidByUserId\":\"%s\",\"participantUserIds\":[\"%s\",\"%s\"],\"description\":\"Test\"}", userId1, userId1, userId2);
        String createResponse = mockMvc.perform(post("/api/groups/g1/expenses")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String expenseId = createResponse.split("\"id\":\"")[1].split("\"")[0];

        mockMvc.perform(delete("/api/groups/g1/expenses/" + expenseId)
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/groups/g1/expenses/" + expenseId)
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("already deleted")));
    }
}
