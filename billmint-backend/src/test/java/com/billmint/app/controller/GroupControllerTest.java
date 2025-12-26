package com.billmint.app.controller;

import com.billmint.app.helper.AuthTestHelper;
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
class GroupControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private GroupRepository groupRepository;
    @Autowired private UserRepository userRepository;

    private String token;
    private String userId1;
    private String userId2;

    @BeforeEach
    void reset() throws Exception {
        groupRepository.deleteAll();
        userRepository.deleteAll();

        AuthTestHelper.RegisteredUser user1 = AuthTestHelper.registerUser(mockMvc, "Asha", "asha@example.com", "password123");
        AuthTestHelper.RegisteredUser user2 = AuthTestHelper.registerUser(mockMvc, "Rahul", "rahul@example.com", "password123");

        this.token = user1.token;
        this.userId1 = user1.userId;
        this.userId2 = user2.userId;
    }

    @Test
    void createGroup_success_withExplicitId() throws Exception {
        String body = "{\"id\":\"g1\",\"name\":\"Roommates\"}";
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is("g1")))
                .andExpect(jsonPath("$.name", is("Roommates")))
                .andExpect(jsonPath("$.memberUserIds", hasSize(0)));
    }

    @Test
    void createGroup_missingName_returns400_validationError() throws Exception {
        String body = "{\"id\":\"g1\"}";
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")))
                .andExpect(jsonPath("$.details.fieldErrors.name", not(emptyOrNullString())));
    }

    @Test
    void addMembers_success() throws Exception {
        String create = "{\"id\":\"g1\",\"name\":\"Trip\"}";
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(create))
                .andExpect(status().isCreated());

        String add = String.format("{\"userIds\":[\"%s\",\"%s\"]}", userId1, userId2);
        mockMvc.perform(post("/api/groups/g1/members")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(add))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.memberUserIds", containsInAnyOrder(userId1, userId2)));
    }

    @Test
    void addMembers_groupNotFound_returns404() throws Exception {
        String add = String.format("{\"userIds\":[\"%s\"]}", userId1);
        mockMvc.perform(post("/api/groups/nope/members")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(add))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    void addMembers_userDoesNotExist_returns400() throws Exception {
        String create = "{\"id\":\"g1\",\"name\":\"Trip\"}";
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(create))
                .andExpect(status().isCreated());

        String add = "{\"userIds\":[\"missing\"]}";
        mockMvc.perform(post("/api/groups/g1/members")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(add))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("BAD_REQUEST")))
                .andExpect(jsonPath("$.message", containsString("does not exist")));
    }

    @Test
    void addMembers_emptyList_returns400_validationError() throws Exception {
        String create = "{\"id\":\"g1\",\"name\":\"Trip\"}";
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(create))
                .andExpect(status().isCreated());

        String add = "{\"userIds\":[]}";
        mockMvc.perform(post("/api/groups/g1/members")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(add))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("VALIDATION_ERROR")));
    }

    @Test
    void getGroup_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/groups/nope")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    void listGroups_returnsArray() throws Exception {
        String body1 = "{\"id\":\"g1\",\"name\":\"Trip\"}";
        String body2 = "{\"id\":\"g2\",\"name\":\"Roommates\"}";
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body1))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body2))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void createGroup_malformedJson_returns400() throws Exception {
        String body = "{\"name\":\"Trip\"";
        mockMvc.perform(post("/api/groups")
                .header("Authorization", AuthTestHelper.getAuthHeader(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("MALFORMED_JSON")));
    }
}
