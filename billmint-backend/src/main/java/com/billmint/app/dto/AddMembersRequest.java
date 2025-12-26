package com.billmint.app.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;

import java.util.List;


public class AddMembersRequest {

    @NotEmpty
    private List<@NotBlank String> userIds;

    public AddMembersRequest() {}

    public List<String> getUserIds() { return userIds; }
    public void setUserIds(List<String> userIds) { this.userIds = userIds; }
}
