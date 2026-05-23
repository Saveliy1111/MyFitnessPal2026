package com.fmi.myfitnesspal.user;

import static com.fmi.myfitnesspal.constants.GlobalConstants.NO_DIGIT_FOUND_IN_PASSWORD_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NO_LETTER_FOUND_IN_PASSWORD_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.NULL_OR_EMPTY_PASSWORD_MESSAGE;
import static com.fmi.myfitnesspal.constants.GlobalConstants.INVALID_PASSWORD_LENGTH_MESSAGE;

public record UserPassword(int passwordHash) {

    public static UserPassword fromRawPassword(String rawPassword) {
        validatePassword(rawPassword);
        return new UserPassword(hashAlgorithm(rawPassword));
    }

    private static void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException(NULL_OR_EMPTY_PASSWORD_MESSAGE);
        }

        if (rawPassword.length() < 8) {
            throw new IllegalArgumentException(INVALID_PASSWORD_LENGTH_MESSAGE);
        }

        boolean hasDigit = rawPassword.chars().anyMatch(Character::isDigit);
        if (!hasDigit) {
            throw new IllegalArgumentException(NO_DIGIT_FOUND_IN_PASSWORD_MESSAGE);
        }

        boolean hasLetter = rawPassword.chars().anyMatch(Character::isLetter);
        if (!hasLetter) {
            throw new IllegalArgumentException(NO_LETTER_FOUND_IN_PASSWORD_MESSAGE);
        }

    }

    public boolean isMatching(String rawPassword) {
        if (rawPassword == null) {
            return false;
        }

        return this.passwordHash == hashAlgorithm(rawPassword);
    }

    private static int hashAlgorithm(String rawPassword) {
        return rawPassword.hashCode();
    }
}
