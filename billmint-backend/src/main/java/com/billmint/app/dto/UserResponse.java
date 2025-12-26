package com.billmint.app.dto;

import com.billmint.app.model.User;

public class UserResponse {
    private String id;
    private String name;
    private String email;

    public static UserResponse from(User user) {
        UserResponse userResponse = new UserResponse();
        userResponse.id = user.getId();
        userResponse.name = user.getName();
        userResponse.email = user.getEmail();
        return userResponse;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
