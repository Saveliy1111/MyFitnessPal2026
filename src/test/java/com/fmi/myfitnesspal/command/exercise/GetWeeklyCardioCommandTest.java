package com.fmi.myfitnesspal.command.exercise;

import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.exercise.ExerciseDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.formatTimeDuration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class GetWeeklyCardioCommandTest {

    @Mock
    private ExerciseDiary diaryMock;

    @Mock
    private WeekDateParser dateParserMock;

    @InjectMocks
    private GetWeeklyCardioCommand command;

    @Test
    void testExecuteValidCommand() throws InvalidCommandException {
        int caloriesBurnedPerDay = 100;
        int durationInMinutesPerDay = 5;
        when(diaryMock.getBurnedDailyCaloriesByCardio(any(LocalDate.class))).thenReturn(caloriesBurnedPerDay);
        when(diaryMock.getDailyCardioDuration(any(LocalDate.class))).thenReturn(durationInMinutesPerDay);

        LocalDate expectedDate = LocalDate.of(2026, 1, 1);
        when(dateParserMock.parseMonday(anyList())).thenReturn(expectedDate);
        when(dateParserMock.calculateWeekNumberFromDate(any(LocalDate.class))).thenReturn(1);

        String resultMessage = command.execute(List.of("01.01.2026"));
        String expectedResult = String.format("Week %d: burned %d kcal, time spent %s",
                1,
                7 * caloriesBurnedPerDay,
                formatTimeDuration(7 * durationInMinutesPerDay)
        );

        assertEquals(expectedResult, resultMessage);
        verify(diaryMock, times(7)).getBurnedDailyCaloriesByCardio(any(LocalDate.class));
        verify(diaryMock, times(7)).getDailyCardioDuration(any(LocalDate.class));
    }

    @Test
    void testExecuteThrowsExceptionWhenNoExercises() throws InvalidCommandException {
        LocalDate expectedDate = LocalDate.of(2026, 1, 1);
        when(dateParserMock.parseMonday(any())).thenReturn(expectedDate);
        when(diaryMock.getBurnedDailyCaloriesByCardio(any(LocalDate.class)))
                .thenThrow(new IllegalArgumentException("No exercises"));

        assertThrows(IllegalArgumentException.class, () -> command.execute(List.of("01.01.2026")));
        verify(diaryMock, times(7)).getBurnedDailyCaloriesByCardio(any(LocalDate.class));
    }

    @Test
    void testExecuteThrowsExceptionWhenInvalidInput() throws InvalidCommandException {
        when(dateParserMock.parseMonday(any())).thenThrow(new InvalidCommandException("Invalid input"));

        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("Invalid input")));
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenLessArguments() throws InvalidCommandException {
        when(dateParserMock.parseMonday(List.of()))
                .thenThrow(new InvalidCommandException("Arguments count not right!"));

        assertThrows(InvalidCommandException.class, () -> command.execute(List.of()),
                "The method should throw InvalidCommandException when there are no arguments");
        verifyNoInteractions(diaryMock);
    }

    @Test
    void testExecuteThrowsExceptionWhenMoreArguments() throws InvalidCommandException {
        List<String> invalidArgs = List.of("12", "2026", "extra argument");
        when(dateParserMock.parseMonday(invalidArgs))
                .thenThrow(new InvalidCommandException("Arguments count not right!"));

        assertThrows(InvalidCommandException.class, () -> command.execute(invalidArgs),
                "The method should throw InvalidCommandException when there are more than 2 arguments");
        verifyNoInteractions(diaryMock);
    }
}
