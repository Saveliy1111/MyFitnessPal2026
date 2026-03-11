package com.fmi.myfitnesspal.command.food;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.food.FoodDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetWeeklyCaloriesCommandTest {
    private final FoodDiary diaryMock = Mockito.mock(FoodDiary.class);
    private final GetWeeklyCaloriesCommand command = new GetWeeklyCaloriesCommand(diaryMock);

    @Test
    void testExecuteValidCommandWithFoodFound() throws InvalidCommandException {
        double caloriesConsumedPerDay = 100;
        double proteinPerDay = 10;
        double carbsPerDay = 10;
        double fatsPerDay = 10;

        when(diaryMock.getDailyCaloriesByDate(any(LocalDate.class))).thenReturn(caloriesConsumedPerDay);
        when(diaryMock.getDailyProteinByDate(any(LocalDate.class))).thenReturn(proteinPerDay);
        when(diaryMock.getDailyCarbsByDate(any(LocalDate.class))).thenReturn(carbsPerDay);
        when(diaryMock.getDailyFatsByDate(any(LocalDate.class))).thenReturn(fatsPerDay);

        String result = command.execute(List.of("1"));
        String expectedMessage = String.format(
                "Week %d: %.1f kcal, {%.1f protein, %.1f carbs, %.1f fats}",
                1,
                caloriesConsumedPerDay * 7,
                proteinPerDay * 7,
                carbsPerDay * 7,
                fatsPerDay * 7
        );

        assertEquals(expectedMessage, result,
                "The command should correctly sum all macros for 7 days");
    }



    @Test
    void testExecuteThrowsExceptionWhenLessArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of()),
                "The method should throw InvalidCommandException when there are no arguments");
    }

    @Test
    void testExecuteThrowsExceptionWhenMoreArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("5", "extra")),
                "The method should throw InvalidCommandException when there are more than 1 arguments");
    }

    @Test
    void testExecuteWithNoFood() throws InvalidCommandException {
        when(diaryMock.getDailyCaloriesByDate(any(LocalDate.class)))
                .thenThrow(new IllegalArgumentException("No calories and macronutrients logged"));


        String result = command.execute(List.of("1"));
        String expectedMessage = String.format(
                "Week %d: %.1f kcal, {%.1f protein, %.1f carbs, %.1f fats}",
                1,
                0.0,
                0.0,
                0.0,
                0.0
        );

        assertEquals(expectedMessage, result,
                "The command should handle missing days gracefully and return 0 totals");
    }
}
