package com.fmi.myfitnesspal.command.exercise;

import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.exercise.Exercise;
import com.fmi.myfitnesspal.exercise.ExerciseDiary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ShowDailyExerciseCommandTest {
    private final ExerciseDiary diaryMock = mock(ExerciseDiary.class);
    private final ShowDailyExerciseCommand command =  new ShowDailyExerciseCommand(diaryMock);

    @Test
    void testExecuteValidCommand() throws InvalidCommandException {
        Exercise pushUpMock = mock(Exercise.class);
        Exercise jogMock = mock(Exercise.class);

        when(pushUpMock.toString()).thenReturn("PushUps");
        when(jogMock.toString()).thenReturn("Jog");
        when(diaryMock.getDailyExercise(any(LocalDate.class))).thenReturn(List.of(pushUpMock, jogMock));

        String expectedMessage = pushUpMock.toString() + System.lineSeparator() + jogMock.toString();
        String resultMessage = command.execute(List.of("12.12.2025"));

        assertEquals(expectedMessage, resultMessage,
                "exercises in both expected and result messages should be lineSeparated");
    }

    @Test
    void testExecuteInvalidDate() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("Invalid Date")),
                "The method should throw InvalidCommandException when the date is not in valid format");
    }

    @Test
    void testExecuteLessArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of()),
                "The method should throw InvalidCommandException when there are no arguments");
    }

    @Test
    void testExecuteMoreArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("12.12.2025", "arg2", "arg3")),
                "The method should throw InvalidCommandException when there are more than 1 arguments");
    }
}
