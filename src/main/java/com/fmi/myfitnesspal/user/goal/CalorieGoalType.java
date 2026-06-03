package com.fmi.myfitnesspal.user.goal;

public enum CalorieGoalType {
    LOSE_WEIGHT(-400),
    MAINTAIN_WEIGHT(0),
    GAIN_WEIGHT(+400);

    private final int calories;

    CalorieGoalType(int calories) {
        this.calories = calories;
    }

    public int getCalories() {
        return calories;
    }
}
