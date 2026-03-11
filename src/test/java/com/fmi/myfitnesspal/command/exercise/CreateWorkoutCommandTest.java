package com.fmi.myfitnesspal.command.exercise;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.exception.UnknownExerciseException;
import com.fmi.myfitnesspal.exercise.Exercise;
import com.fmi.myfitnesspal.exercise.ExercisePool;
import com.fmi.myfitnesspal.exercise.Workout;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CreateWorkoutCommandTest {
    private final ExercisePool poolMock = mock(ExercisePool.class);
    private final CreateWorkoutCommand command = new CreateWorkoutCommand(poolMock);

    @Test
    void testExecuteValidCommand() throws UnknownExerciseException, InvalidCommandException {
        Exercise pushUpMock = mock(Exercise.class);
        Exercise squatMock = mock(Exercise.class);

        when(poolMock.getExerciseByName("PushUp")).thenReturn(pushUpMock);
        when(poolMock.getExerciseByName("Squat")).thenReturn(squatMock);

       String resultMessage = command.execute(List.of("MorningRoutine", "PushUp", "Squat"));

       assertEquals("MorningRoutine was created successfully!", resultMessage);
        verify(poolMock).createExercise(any(Workout.class));
    }

    @Test
    void testExecuteNonExistingExercise() throws UnknownExerciseException, InvalidCommandException {
        Exercise pushUpMock = mock(Exercise.class);

        when(poolMock.getExerciseByName("PushUp")).thenThrow(UnknownExerciseException.class);
        String resultMessage = command.execute(List.of("MorningRoutine", "PushUp"));

        assertEquals(GlobalConstants.NOT_EXISTING_EXERCISE_MESSAGE, resultMessage);
    }

    @Test
    void testExecuteNoArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of()),
                "The method should throw InvalidCommandException when there are no arguments");
    }

    @Test
    void testExecuteLessArguments() {
        assertThrows(InvalidCommandException.class, () -> command.execute(List.of("MorningRoutine")),
                "The method should throw InvalidCommandException when the count of the arguments is less than 2");
    }
}
