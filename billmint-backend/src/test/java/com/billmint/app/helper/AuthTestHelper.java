package com.billmint.app.helper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AuthTestHelper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String registerAndLogin(MockMvc mockMvc, String name, String email, String password) throws Exception {
        String registerJson = String.format(
            "{\"name\":\"%s\",\"email\":\"%s\",\"password\":\"%s\"}",
            name, email, password
        );

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(responseBody);
        return jsonNode.get("token").asText();
    }

    public static String getAuthHeader(String token) {
        return "Bearer " + token;
    }

    public static class RegisteredUser {
        public final String token;
        public final String userId;
        public final String email;
        public final String name;

        public RegisteredUser(String token, String userId, String email, String name) {
            this.token = token;
            this.userId = userId;
            this.email = email;
            this.name = name;
        }
    }

    public static RegisteredUser registerUser(MockMvc mockMvc, String name, String email, String password) throws Exception {
        String registerJson = String.format(
            "{\"name\":\"%s\",\"email\":\"%s\",\"password\":\"%s\"}",
            name, email, password
        );

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        JsonNode jsonNode = objectMapper.readTree(responseBody);

        return new RegisteredUser(
            jsonNode.get("token").asText(),
            jsonNode.get("userId").asText(),
            jsonNode.get("email").asText(),
            jsonNode.get("name").asText()
        );
    }
}
