package com.billmint.app.service;

import com.billmint.app.dto.UserCreateRequest;
import com.billmint.app.exception.BadRequestException;
import com.billmint.app.exception.NotFoundException;
import com.billmint.app.model.User;
import com.billmint.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) { this.userRepository = userRepository; }

    public User create(UserCreateRequest req) {
        String id = (req.getId() == null || req.getId().isBlank()) ? UUID.randomUUID().toString() : req.getId().trim();

        if (userRepository.existsById(id)) {
            throw new BadRequestException("User already exists: " + id);
        }
        return userRepository.save(new User(id, req.getName().trim(), req.getEmail()));
    }

    public User get(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
    }

    public List<User> list() {
        return userRepository.findAll();
    }
}
