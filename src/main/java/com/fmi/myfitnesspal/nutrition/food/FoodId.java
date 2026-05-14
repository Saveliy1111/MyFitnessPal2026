package com.fmi.myfitnesspal.nutrition.food;

public record FoodId(String brand, String description) {
    public FoodId {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Food description cannot be null or empty.");
        }
    }
}
