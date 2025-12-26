package com.billmint.app.controller;

import com.billmint.app.helper.AuthTestHelper;
import com.billmint.app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void reset() { userRepository.deleteAll(); }

    @Test
    void getUser_withAuth_success() throws Exception {
        AuthTestHelper.RegisteredUser user = AuthTestHelper.registerUser(mockMvc, "Asha", "asha@example.com", "password123");

        mockMvc.perform(get("/api/users/" + user.userId)
                .header("Authorization", AuthTestHelper.getAuthHeader(user.token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(user.userId)))
                .andExpect(jsonPath("$.name", is("Asha")))
                .andExpect(jsonPath("$.email", is("asha@example.com")));
    }

    @Test
    void getUser_withoutAuth_returns403() throws Exception {
        mockMvc.perform(get("/api/users/someId"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getUser_notFound_returns404() throws Exception {
        String token = AuthTestHelper.registerAndLogin(mockMvc, "Test User", "test@example.com", "password123");

        mockMvc.perform(get("/api/users/nope")
                .header("Authorization", AuthTestHelper.getAuthHeader(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is("NOT_FOUND")));
    }

    @Test
    void listUsers_withAuth_returnsArray() throws Exception {
        AuthTestHelper.registerUser(mockMvc, "Asha", "asha@example.com", "password123");
        AuthTestHelper.RegisteredUser user2 = AuthTestHelper.registerUser(mockMvc, "Meera", "meera@example.com", "password123");

        mockMvc.perform(get("/api/users")
                .header("Authorization", AuthTestHelper.getAuthHeader(user2.token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void listUsers_withoutAuth_returns403() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());
    }
}
