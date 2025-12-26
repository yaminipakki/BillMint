package com.billmint.app.repository;

import com.billmint.app.model.User;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {

    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, User> usersByEmail = new ConcurrentHashMap<>();

    public User save(User user) {
        users.put(user.getId(), user);
        if (user.getEmail() != null) {
            usersByEmail.put(user.getEmail().toLowerCase(), user);
        }
        return user;
    }

    public Optional<User> findById(String id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        return Optional.ofNullable(usersByEmail.get(email.toLowerCase()));
    }

    public boolean existsById(String id) {
        return users.containsKey(id);
    }

    public boolean existsByEmail(String email) {
        if (email == null) return false;
        return usersByEmail.containsKey(email.toLowerCase());
    }

    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    public void deleteAll() {
        users.clear();
        usersByEmail.clear();
    }
}
