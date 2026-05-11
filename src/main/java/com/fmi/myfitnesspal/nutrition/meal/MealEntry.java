package com.fmi.myfitnesspal.nutrition.meal;

import com.fmi.myfitnesspal.nutrition.EatingTime;

import java.time.LocalDate;

public record MealEntry(LocalDate loggedDate, EatingTime eatingTime, Meal meal) {
}
