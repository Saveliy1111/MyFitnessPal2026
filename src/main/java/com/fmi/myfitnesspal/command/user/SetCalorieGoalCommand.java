package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.command.utility.BaseCalorieCalculator;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserBuilder;
import com.fmi.myfitnesspal.user.UserHolder;
import com.fmi.myfitnesspal.user.goal.GoalType;
import com.fmi.myfitnesspal.user.sex.Sex;

import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;

public final class SetCalorieGoalCommand implements ExecutableCommand {
    private static final int ARGUMENTS_COUNT = 2;
    private static final String COMMAND_NAME = "set-calorie-goal";

    private final UserHolder userHolder;
    private final BaseCalorieCalculator calorieCalculator;

    public SetCalorieGoalCommand(UserHolder userHolder, BaseCalorieCalculator calorieCalculator) {
        this.userHolder = userHolder;
        this.calorieCalculator = calorieCalculator;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        try {
            Sex sex = Sex.valueOf(arguments.get(0).toUpperCase());
            GoalType goalType = GoalType.valueOf(arguments.get(1).toUpperCase());

            int baseCalories = calorieCalculator.getBaseCaloriesBy(sex);
            int targetCalories = baseCalories + goalType.getCalories();

            User currentUser = userHolder.getUser();
            User updatedUser = new UserBuilder(currentUser)
                    .setSex(sex)
                    .setDailyCalorieGoal(targetCalories)
                    .build();

            userHolder.setUser(updatedUser);

            return "Calorie goal set to " + targetCalories + ".";

        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Invalid sex or goal type provided.");
        }
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <sex> <goal>";
    }
}
