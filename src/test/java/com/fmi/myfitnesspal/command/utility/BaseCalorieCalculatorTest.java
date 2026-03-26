package com.fmi.myfitnesspal.command.utility;

import com.fmi.myfitnesspal.user.calorie_intake_calculator.BaseCalorieCalculator;
import com.fmi.myfitnesspal.user.sex.Sex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class BaseCalorieCalculatorTest {

    private BaseCalorieCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new BaseCalorieCalculator();
    }

    @Test
    void testGetBaseCaloriesByMaleShouldReturn2400() {
        int result = calculator.getBaseCaloriesBy(Sex.MALE);
        assertEquals(2400, result);
    }

    @Test
    void testGetBaseCaloriesByFemaleShouldReturn2000() {
        int result = calculator.getBaseCaloriesBy(Sex.FEMALE);
        assertEquals(2000, result);
    }

    @Test
    void testGetBaseCaloriesByNullShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.getBaseCaloriesBy(null));
    }
}
