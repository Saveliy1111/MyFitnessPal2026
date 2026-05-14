package com.fmi.myfitnesspal.nutrition.meal;

public record MealId(String name, String description) {
    public MealId {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Meal name cannot be null or empty.");
        }
    }
}
