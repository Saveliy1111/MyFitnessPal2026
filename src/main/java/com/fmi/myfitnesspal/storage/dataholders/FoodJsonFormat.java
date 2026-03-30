package com.fmi.myfitnesspal.storage.dataholders;

public record FoodJsonFormat(
        String brand,
        String description,
        double servingSize,
        double calories,
        Double carbs,
        Double fats,
        Double protein
) {

}
