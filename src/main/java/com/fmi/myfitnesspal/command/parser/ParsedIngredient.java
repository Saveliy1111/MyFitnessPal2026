package com.fmi.myfitnesspal.command.parser;

public record ParsedIngredient(
        String foodBrand,
        String foodDescription,
        double servingSize
) {
}
