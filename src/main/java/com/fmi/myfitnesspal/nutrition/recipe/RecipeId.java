package com.fmi.myfitnesspal.nutrition.recipe;

public record RecipeId(String name) {
    public RecipeId {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipe name cannot be null or empty.");
        }
    }
}
