package com.billmint.app.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Group {

    private final String id;
    private final String name;
    private final Set<String> memberUserIds = new HashSet<>();

    public Group(String id, String name) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name must not be blank");
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public Set<String> getMemberUserIds() {
        return Collections.unmodifiableSet(memberUserIds);
    }

    public void addMember(String userId) {
        if (userId == null || userId.isBlank()) throw new IllegalArgumentException("userId must not be blank");
        memberUserIds.add(userId);
    }

    public boolean isMember(String userId) {
        return memberUserIds.contains(userId);
    }
}
