package com.fmi.myfitnesspal.utility.validator;

public final class Validator {
    private Validator() { }

    public static void requireNotNull(Object argument, String errorMessage) {
        if (argument == null) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static void requireNonNegative(double argument, String errorMessage) {
        if (argument < 0) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
