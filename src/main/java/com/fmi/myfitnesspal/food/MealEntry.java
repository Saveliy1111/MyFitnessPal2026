package com.fmi.myfitnesspal.food;

import java.time.LocalDate;

public record MealEntry(LocalDate loggedDate, EatingTime eatingTime, Meal meal) {
}
