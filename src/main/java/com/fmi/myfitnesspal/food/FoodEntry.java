package com.fmi.myfitnesspal.food;

import java.time.LocalDate;

public record FoodEntry(LocalDate loggedDate, EatingTime eatingTime, Food food) {
}
