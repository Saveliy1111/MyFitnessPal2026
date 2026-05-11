package com.fmi.myfitnesspal.command.nutrition.report;

import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetWeeklyCaloriesCommandTest {
    @Mock
    private FoodDiary diaryMock;

    @Mock
    private WeekDateParser dateParserMock;

    @InjectMocks
    private GetWeeklyCaloriesCommand command;

    @Test
    void testExecuteValidCommandWithFoodFound() throws InvalidCommandException {
        double caloriesConsumedPerDay = 1000;
        double proteinPerDay = 100;
        double carbsPerDay = 50;
        double fatsPerDay = 30;
        when(diaryMock.getDailyCaloriesByDate(any(LocalDate.class))).thenReturn(caloriesConsumedPerDay);
        when(diaryMock.getDailyProteinByDate(any(LocalDate.class))).thenReturn(proteinPerDay);
        when(diaryMock.getDailyCarbsByDate(any(LocalDate.class))).thenReturn(carbsPerDay);
        when(diaryMock.getDailyFatsByDate(any(LocalDate.class))).thenReturn(fatsPerDay);

        LocalDate expectedDate = LocalDate.of(2026, 1, 1);
        when(dateParserMock.parseMonday(anyList())).thenReturn(expectedDate);
        when(dateParserMock.calculateWeekNumberFromDate(any(LocalDate.class))).thenReturn(1);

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
        verify(diaryMock, times(7)).getDailyCaloriesByDate(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyProteinByDate(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyCarbsByDate(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyFatsByDate(any(LocalDate.class));
    }

    @Test
    void testExecuteThrowsExceptionWhenLessArguments() throws InvalidCommandException {
        when(dateParserMock.parseMonday(List.of())).
                thenThrow(new InvalidCommandException("Arguments count not right!"));

        assertThrows(InvalidCommandException.class, () -> command.execute(List.of()),
                "The method should throw InvalidCommandException when there are no arguments");
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenMoreArguments() throws InvalidCommandException {
        List<String> invalidArguments = List.of("5", "2026", "extra argument");
        when(dateParserMock.parseMonday(invalidArguments))
                .thenThrow(new InvalidCommandException("Arguments count not right!"));

        assertThrows(InvalidCommandException.class, () -> command.execute(invalidArguments),
                "The method should throw InvalidCommandException when there are more than 2 arguments");
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenNoFoodAdded() throws InvalidCommandException {
        LocalDate expectedDate = LocalDate.of(2026, 1, 1);
        when(dateParserMock.parseMonday(any())).thenReturn(expectedDate);

        assertThrows(IllegalArgumentException.class, () -> command.execute(List.of("5")));
        verify(diaryMock, times(7)).getDailyCaloriesByDate(any(LocalDate.class));
    }
}
