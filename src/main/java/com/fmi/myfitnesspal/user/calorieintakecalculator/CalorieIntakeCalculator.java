package com.fmi.myfitnesspal.user.calorieintakecalculator;

import com.fmi.myfitnesspal.user.goal.CalorieGoalType;
import com.fmi.myfitnesspal.user.sex.Sex;

public final class CalorieIntakeCalculator {

    private static final int MALE_BASE_CALORIES = 2400;
    private static final int FEMALE_BASE_CALORIES = 2000;

    public int getBaseCaloriesBy(Sex sex) {
        if (sex == null) {
            throw new IllegalArgumentException("Sex cannot be null");
        }

        return sex == Sex.MALE ? MALE_BASE_CALORIES : FEMALE_BASE_CALORIES;
    }

    public int getTargetCaloriesBy(Sex sex, CalorieGoalType calorieGoalType) {
        if (calorieGoalType == null) {
            throw new IllegalArgumentException("GoalType cannot be null");
        }
        int baseCalories = getBaseCaloriesBy(sex);
        int targetCalories = baseCalories + calorieGoalType.getCalories();

        return targetCalories;
    }
}
