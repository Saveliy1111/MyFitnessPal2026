package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.activitylevel.ActivityLevel;
import com.fmi.myfitnesspal.user.country.Country;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.height.LengthMeasurementUnit;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import com.fmi.myfitnesspal.user.weight.Weight;
import com.fmi.myfitnesspal.user.weight.WeightMeasurementUnit;

import java.util.List;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.isValidUsername;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseInt;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validatePositiveValues;

public final class CreateUserCommand implements ExecutableCommand {

    private static final int ARGUMENTS_COUNT = 10;
    private static final String COMMAND_NAME = "create-user";

    private final UserPool userPool;

    public CreateUserCommand(UserPool userPool) {
        this.userPool = userPool;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        UserName userName = extractUserName(arguments.get(0));
        User newUser = parseUser(userName, arguments);

        userPool.addUser(newUser);

        return "Successfully created user: " + userName.userName();
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return COMMAND_NAME
                + " <username> <height> <height_unit> <weight> <weight_unit> <age> <sex> "
                + "<country> <activityLevel> <dailyCalories>";
    }

    private UserName extractUserName(String rawUsername) throws InvalidCommandException {
        if (!isValidUsername(rawUsername)) {
            throw new InvalidCommandException("Invalid username. "
                    + "Only alphanumeric characters, dashes, and underscores are allowed (max 50 chars).");
        }
        return new UserName(rawUsername);
    }

    private User parseUser(UserName userName, List<String> arguments) throws InvalidCommandException {
        try {
            int heightValue = parseInt(arguments.get(1));
            int weightValue = parseInt(arguments.get(3));
            int age = parseInt(arguments.get(5));
            int dailyCalories = parseInt(arguments.get(9));

            validatePositiveValues(heightValue, weightValue, age, dailyCalories);

            LengthMeasurementUnit heightUnit = LengthMeasurementUnit.valueOf(arguments.get(2).toUpperCase());
            WeightMeasurementUnit weightUnit = WeightMeasurementUnit.valueOf(arguments.get(4).toUpperCase());
            Sex sex = Sex.valueOf(arguments.get(6).toUpperCase());
            Country country = Country.valueOf(arguments.get(7).toUpperCase());
            ActivityLevel activityLevel = ActivityLevel.valueOf(arguments.get(8).toUpperCase());

            Height height = new Height(heightValue, heightUnit);
            Weight weight = new Weight(weightValue, weightUnit);

            return new User(userName, height, weight, age, sex, country, activityLevel, dailyCalories);

        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Invalid argument format."
                    + " Please ensure enums (units, sex, country, activity) are correctly typed.", e);
        }
    }
}
