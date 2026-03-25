package com.fmi.myfitnesspal.command.utility;

import com.fmi.myfitnesspal.user.sex.Sex;

public final class BaseCalorieCalculator {

    private static final int MALE_BASE_CALORIES = 2400;
    private static final int FEMALE_BASE_CALORIES = 2000;

    public int getBaseCaloriesBy(Sex sex) {
        if (sex == null) {
            throw new IllegalArgumentException("Sex cannot be null");
        }

        return sex == Sex.MALE ? MALE_BASE_CALORIES : FEMALE_BASE_CALORIES;
    }
}
