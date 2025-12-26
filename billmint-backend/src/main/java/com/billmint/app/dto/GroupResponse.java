package com.billmint.app.dto;

import com.billmint.app.model.Group;

import java.util.Set;

public class GroupResponse {
    private String id;
    private String name;
    private Set<String> memberUserIds;

    public static GroupResponse from(Group g) {
        GroupResponse r = new GroupResponse();
        r.id = g.getId();
        r.name = g.getName();
        r.memberUserIds = g.getMemberUserIds();
        return r;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Set<String> getMemberUserIds() { return memberUserIds; }
}
