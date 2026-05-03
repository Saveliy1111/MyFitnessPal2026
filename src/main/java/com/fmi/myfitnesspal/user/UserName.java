package com.fmi.myfitnesspal.user;

public record UserName(String userName) {
    public UserName {
        if (userName == null || userName.isBlank()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
    }
}
