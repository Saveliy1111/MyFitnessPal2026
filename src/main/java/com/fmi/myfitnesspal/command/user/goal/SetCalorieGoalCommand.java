package com.fmi.myfitnesspal.command.user.goal;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.user.calorieintakecalculator.CalorieIntakeCalculator;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.goal.CalorieGoalType;
import com.fmi.myfitnesspal.user.goal.DailyCalorieGoal;
import com.fmi.myfitnesspal.user.userpool.UserPool;

import java.util.List;
import java.util.Optional;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class SetCalorieGoalCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 1;
    private static final String COMMAND_NAME = "set-calorie-goal";

    private final CurrentSessionUser currentSessionUser;
    private final CalorieIntakeCalculator calorieCalculator;
    private final UserPool userPool;

    public SetCalorieGoalCommand(CurrentSessionUser currentSessionUser,
                                 CalorieIntakeCalculator calorieCalculator,
                                 UserPool userPool) {
        this.currentSessionUser = currentSessionUser;
        this.calorieCalculator = calorieCalculator;
        this.userPool = userPool;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        User currentUser = currentSessionUser.getUser();
        if (currentUser == null) {
            throw new InvalidCommandException("No active user session. Please use 'switch-user' first.");
        }

        try {
            CalorieGoalType calorieGoalType = CalorieGoalType.valueOf(arguments.get(0).toUpperCase());

            int targetCalories = calorieCalculator.getTargetCaloriesBy(currentUser.getSex(), calorieGoalType);

            User updatedUser = currentUser.toBuilder()
                    .setDailyCalorieGoal(Optional.of(new DailyCalorieGoal(targetCalories)))
                    .build();

            userPool.updateUser(updatedUser);
            currentSessionUser.setUser(updatedUser);

            return "Calorie goal successfully set to " + targetCalories + " kcal for user "
                    + currentUser.getUserName().userName() + ".";

        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Invalid goal type provided. Use a valid GoalType.");
        }
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <goal>";
    }
}
