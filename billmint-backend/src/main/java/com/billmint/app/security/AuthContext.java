package com.billmint.app.security;

import com.billmint.app.model.User;
import com.billmint.app.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthContext {

    private final UserService userService;

    public AuthContext(UserService userService) {
        this.userService = userService;
    }

    public static String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return authentication.getName();
    }

    public User getCurrentUser() {
        String userId = getCurrentUserId();
        if (userId == null) {
            return null;
        }
        return userService.get(userId);
    }
}
