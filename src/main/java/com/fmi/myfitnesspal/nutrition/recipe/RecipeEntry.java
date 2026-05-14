package com.fmi.myfitnesspal.nutrition.recipe;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import java.time.LocalDate;

public record RecipeEntry(LocalDate loggedDate, EatingTime eatingTime, Recipe recipe) {
}
