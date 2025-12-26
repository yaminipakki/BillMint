package com.billmint.app.repository;

import com.billmint.app.model.Group;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class GroupRepository {

    private final Map<String, Group> groups = new ConcurrentHashMap<>();

    public Group save(Group group) {
        groups.put(group.getId(), group);
        return group;
    }

    public Optional<Group> findById(String id) {
        return Optional.ofNullable(groups.get(id));
    }

    public boolean existsById(String id) {
        return groups.containsKey(id);
    }

    public List<Group> findAll() {
        return new ArrayList<>(groups.values());
    }

    public void deleteAll() {
        groups.clear();
    }
}
