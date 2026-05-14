package com.fmi.myfitnesspal.nutrition.food;

import com.fmi.myfitnesspal.nutrition.EatingTime;

import java.time.LocalDate;

public record FoodEntry(LocalDate loggedDate, EatingTime eatingTime, Food food) {
}
