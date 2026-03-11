package com.fmi.myfitnesspal.command.exercise;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.exercise.ExerciseDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.formatTimeDuration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetWeeklyCardioCommandTest {
    private final ExerciseDiary diaryMock = Mockito.mock(ExerciseDiary.class);
    private final GetWeeklyCardioCommand command = new GetWeeklyCardioCommand(diaryMock);

    @Test
    void testExecuteValidCommand() throws InvalidCommandException {
        int caloriesBurnedPerDay = 100;
        int durationInMinutesPerDay = 5;
        when(diaryMock.getBurnedDailyCaloriesByCardio(any(LocalDate.class))).thenReturn(caloriesBurnedPerDay);
        when(diaryMock.getDailyCardioDuration(any(LocalDate.class))).thenReturn(durationInMinutesPerDay);

        String resultMessage = command.execute(List.of("01.01.2026"));
        String expectedResult = String.format("Week %d: burned %d kcal, time spent %s",
                1,
                7 * caloriesBurnedPerDay,
                formatTimeDuration(7 * durationInMinutesPerDay)
        );

        assertEquals(expectedResult, resultMessage);
    }
    @Test
    void testExecuteWithNoExercises() throws InvalidCommandException {
        when(diaryMock.getBurnedDailyCaloriesByCardio(any(LocalDate.class)))
                .thenThrow(new IllegalArgumentException("No exercises"));

        String resultMessage = command.execute(List.of("1"));
        String expectedDuration = formatTimeDuration(0);
        String expectedMessage = String.format("Week 1: burned 0 kcal, time spent %s", expectedDuration);

        assertEquals(expectedMessage, resultMessage,
                "The command should handle missing days gracefully and return 0 totals");
    }

    @Test
    void testExecuteInvalidInput() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("Invalid input")));
    }

    @Test
    void testExecuteLessArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of()),
                "The method should throw InvalidCommandException when there are no arguments");
    }

    @Test
    void testExecuteMoreArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("12", "extra")),
                "The method should throw InvalidCommandException when there are more than 1 arguments");
    }
}
