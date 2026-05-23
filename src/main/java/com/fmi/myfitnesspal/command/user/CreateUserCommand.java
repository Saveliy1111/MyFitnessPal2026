package com.fmi.myfitnesspal.command.user;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.UserPassword;
import com.fmi.myfitnesspal.user.activitylevel.ActivityLevel;
import com.fmi.myfitnesspal.user.country.Country;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.height.LengthMeasurementUnit;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import com.fmi.myfitnesspal.user.weight.Weight;
import com.fmi.myfitnesspal.user.weight.WeightMeasurementUnit;

import java.util.List;
import java.util.Optional;

import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseInt;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validatePositiveValues;

public final class CreateUserCommand implements ExecutableCommand {

    private static final int ARGUMENTS_COUNT = 11;
    private static final String COMMAND_NAME = "create-user";

    private final UserPool userPool;

    public CreateUserCommand(UserPool userPool) {
        this.userPool = userPool;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        UserName userName = extractUserName(arguments.get(0));
        UserPassword password = extractPassword(arguments.get(1));
        User newUser = parseUser(userName, password, arguments);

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
                + " <username> <password> <height> <height_unit> <weight> <weight_unit> <age> <sex> "
                + "<country> <activityLevel> <dailyCalories>";
    }

    private UserName extractUserName(String rawUsername) throws InvalidCommandException {
        try {
            return new UserName(rawUsername);
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException(e.getMessage());
        }
    }

    private UserPassword extractPassword(String rawPassword) throws InvalidCommandException {
        try {
            return UserPassword.fromRawPassword(rawPassword);
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException(e.getMessage());
        }
    }

    private User parseUser(UserName userName, UserPassword password, List<String> arguments)
            throws InvalidCommandException {
        try {
            int heightValue = parseInt(arguments.get(2));
            int weightValue = parseInt(arguments.get(4));
            int age = parseInt(arguments.get(6));
            int dailyCaloriesValue = parseInt(arguments.get(10));

            validatePositiveValues(heightValue, weightValue, age, dailyCaloriesValue);

            LengthMeasurementUnit heightUnit = LengthMeasurementUnit.valueOf(arguments.get(3).toUpperCase());
            WeightMeasurementUnit weightUnit = WeightMeasurementUnit.valueOf(arguments.get(5).toUpperCase());
            Height height = new Height(heightValue, heightUnit);
            Weight weight = new Weight(weightValue, weightUnit);

            Sex sex = Sex.valueOf(arguments.get(7).toUpperCase());

            Optional<Country> country = Optional.of(Country.valueOf(arguments.get(8).toUpperCase()));
            Optional<ActivityLevel> activityLevel = Optional.of(ActivityLevel.valueOf(arguments.get(9).toUpperCase()));
            Optional<Integer> dailyCalories = Optional.of(dailyCaloriesValue);

            return User.builder(userName, password, height, weight, age, sex)
                    .setCountry(country)
                    .setActivityLevel(activityLevel)
                    .setDailyCalorieGoal(dailyCalories)
                    .build();

        } catch (IllegalArgumentException exception) {
            throw new InvalidCommandException("Invalid argument format. "
                    + "Please ensure enums (units, sex, country, activity) are correctly typed. "
                    + "Details: " + exception.getMessage(), exception);
        }
    }
}
