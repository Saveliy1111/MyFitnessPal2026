package com.fmi.myfitnesspal.user;


import static com.fmi.myfitnesspal.constants.GlobalConstants.INVALID_USERNAME_FORMAT_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.INVALID_USERNAME_LENGTH_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NULL_OR_EMPTY_USERNAME_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.USERNAME_REGEX;

public record UserName(String userName) {
    public UserName {
        validateUserName(userName);
    }

    public static void validateUserName(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(NULL_OR_EMPTY_USERNAME_MESSAGE);
        }

        if (username.length() > 50) {
            throw new IllegalArgumentException(INVALID_USERNAME_LENGTH_MESSAGE);
        }

        if (!username.matches(USERNAME_REGEX)) {
            throw new IllegalArgumentException(INVALID_USERNAME_FORMAT_MESSAGE);
        }
    }
}
