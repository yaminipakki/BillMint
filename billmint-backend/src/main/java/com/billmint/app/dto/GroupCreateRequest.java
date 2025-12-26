package com.billmint.app.dto;

import jakarta.validation.constraints.NotBlank;


public class GroupCreateRequest {

    private String id;

    @NotBlank
    private String name;

    public GroupCreateRequest() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
