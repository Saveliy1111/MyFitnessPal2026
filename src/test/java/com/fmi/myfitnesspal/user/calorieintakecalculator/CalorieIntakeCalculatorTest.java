package com.fmi.myfitnesspal.user.calorieintakecalculator;

import com.fmi.myfitnesspal.user.goal.CalorieGoalType;
import com.fmi.myfitnesspal.user.sex.Sex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class CalorieIntakeCalculatorTest {

    private CalorieIntakeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CalorieIntakeCalculator();
    }

    @Test
    void testGetBaseCaloriesByMaleShouldReturn2400() {
        int resultCalories = calculator.getBaseCaloriesBy(Sex.MALE);
        assertEquals(2400, resultCalories);
    }

    @Test
    void testGetBaseCaloriesByFemaleShouldReturn2000() {
        int resultCalories = calculator.getBaseCaloriesBy(Sex.FEMALE);
        assertEquals(2000, resultCalories);
    }

    @Test
    void testGetBaseCaloriesByNullShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.getBaseCaloriesBy(null));
    }

    @Test
    void testGetTargetCaloriesByMaleAndValidGoal() {
        int resultCalories = calculator.getTargetCaloriesBy(Sex.MALE, CalorieGoalType.LOSE_WEIGHT);
        assertEquals(2000, resultCalories);
    }

    @Test
    void testGetTargetCaloriesByFemaleAndValidGoal() {
        int resultCalories = calculator.getTargetCaloriesBy(Sex.FEMALE, CalorieGoalType.LOSE_WEIGHT);
        assertEquals(1600, resultCalories);
    }

    @Test
    void testGetTargetCaloriesByInvalidGoalShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.getTargetCaloriesBy(Sex.MALE, null));
    }
}
