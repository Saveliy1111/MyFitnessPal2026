package com.fmi.myfitnesspal.utility.validator;

public final class Validator {
    private Validator() { }

    public static void requireNotNull(Object argument, String errorMessage) {
        if (argument == null) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
