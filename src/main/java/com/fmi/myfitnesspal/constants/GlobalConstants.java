package com.fmi.myfitnesspal.constants;

public final class GlobalConstants {



    private GlobalConstants() {
    }
    public static final String GUEST_USERNAME = "Guest";

    public static final String NOT_EXISTING_EATING_TIME_MESSAGE = "This eating time does not exist!";
    public static final String NOT_VALID_ARGUMENTS_NEGATIVE_VALUE_MESSAGE = "All values should be positive!";
    public static final String ALREADY_ADDED_USER_MESSAGE = "This user already exists!";
    public static final String NOT_EXISTING_USER_MESSAGE = "This user does not exist!";
    public static final String NOT_EXISTING_EXERCISE_MESSAGE = "No such exercise!";
    public static final String NOT_EXISTING_FOOD_MESSAGE = "No such food in the food pool!";
    public static final String NOT_EXISTING_MEAL_MESSAGE = "No such meal in the meal pool!";
    public static final String NOT_EXISTING_RECIPE_MESSAGE = "No such recipe in the recipe pool!";
    public static final String ALREADY_ADDED_FOOD_MESSAGE = "This food was already added!";
    public static final String ALREADY_ADDED_MEAL_MESSAGE = "This meal was already added!";
    public static final String ALREADY_ADDED_RECIPE_MESSAGE = "This recipe was already added!";
    public static final String NOT_EXISTING_FOOD_IN_MEAL_MESSAGE = "No such food in this meal!";
    public static final String FOOD_NOT_CONSUMED_MESSAGE = "No such food eaten in this part of the day!";
    public static final String MEAL_NOT_CONSUMED_MESSAGE = "No such meal eaten in this part of the day!";
    public static final String RECIPE_SERVING_NOT_CONSUMED_MESSAGE = "No such recipe eaten in this part of the day!";
    public static final String NOT_VALID_DOUBLE_MESSAGE = "The provided number is not valid double!";

    public static final String SUCCESSFULLY_CREATED_FOOD_MESSAGE = "Food created successfully!";
    public static final String SUCCESSFULLY_ADDED_FOOD_MESSAGE = "Food added successfully!";
    public static final String SUCCESSFULLY_REMOVED_FOOD_MESSAGE = "Food removed successfully!";
    public static final String NO_FOODS_LOGGED_MESSAGE = "There are no foods logged for this date";

    public static final String SUCCESSFULLY_CREATED_MEAL_MESSAGE = "Meal created successfully!";
    public static final String SUCCESSFULLY_ADDED_MEAL_MESSAGE = "Meal added successfully!";
    public static final String SUCCESSFULLY_REMOVED_MEAL_MESSAGE = "Meal removed successfully!";
    public static final String NO_MEALS_LOGGED_MESSAGE = "There are no meals logged for this date";

    public static final String SUCCESSFULLY_CREATED_RECIPE_MESSAGE = "Recipe created successfully!";
    public static final String SUCCESSFULLY_ADDED_RECIPE_MESSAGE = "Recipe added successfully!";
    public static final String SUCCESSFULLY_REMOVED_RECIPE_MESSAGE = "Recipe removed successfully!";
    public static final String NO_RECIPES_LOGGED_MESSAGE = "There are no recipes logged for this date";

    public static final String NOT_VALID_ARGUMENTS_COUNT_MESSAGE = "Arguments count not right!";
    public static final String NO_ARGUMENTS_REQUIRED_MESSAGE = "This command does not require arguments!";
    public static final String NOT_EXISTING_DATE_IN_FOOD_DIARY_MESSAGE = "There is no such date in your food diary!";
    public static final String NOT_EXISTING_DATE_IN_EXERCISE_DIARY_MESSAGE
            = "There is no such date in your exercise diary!";
    public static final String EMPTY_WEEK_ENTRY_IN_DIARY_MESSAGE = "There is no data for this week in your diary!";
    public static final String SUCCESSFULLY_CREATED_PIE_CHART_MESSAGE = "Successfully created pie chart!";

    public static final String EMPTY_OPTIONAL_VALUE = "no";
    public static final String EXIT_COMMAND = "exit";

    public static final String DAILY_CALORIES_PIE_CHART_COMMAND_NAME = "show-daily-calories-chart";
    public static final String DAILY_MACROS_PIE_CHART_COMMAND_NAME = "show-daily-macronutrients-chart";
    public static final String WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME = "show-weekly-macronutrients-chart";

    public static final String FOOD_POOL_FILE_NAME = "food-pool.json";
    public static final String WATER_DIARY_FILE_NAME = "water-diary.json";
    public static final String MEAL_POOL_FILE_NAME = "meal-pool.json";
    public static final String FOOD_DIARY_FILE_NAME = "food-diary.json";
    public static final String USER_POOL_FILE_NAME = "users.json";
    public static final String RECIPE_POOL_FILE_NAME = "recipe-pool.json";

    public static final String BASE_DIRECTORY = "data";
    public static final String USERS_DIRECTORY = "users";

    public static final String USERNAME_REGEX = "^[a-zA-Z0-9_-]{1,50}$";
    public static final String INVALID_USERNAME_FORMAT_MESSAGE = "Only alphanumeric characters,"
            + " dashes, and underscores are allowed !";
    public static final String INVALID_USERNAME_LENGTH_MESSAGE = "User name cannot be longer than 50 characters!";
    public static final String NULL_OR_EMPTY_USERNAME_MESSAGE = "User name cannot be null or empty!";

    public static final String NO_LETTER_FOUND_IN_PASSWORD_MESSAGE = "Password must contain at least one letter!";
    public static final String NO_DIGIT_FOUND_IN_PASSWORD_MESSAGE = "Password must contain at least one digit!";
    public static final String INVALID_PASSWORD_LENGTH_MESSAGE = "Password cannot be null or empty!";
    public static final String NULL_OR_EMPTY_PASSWORD_MESSAGE = "Password cannot be null or empty!";
    public static final String NOT_MATCHING_PASSWORD_MESSAGE = "Password does not match!";

    public static final int ARGUMENTS_PER_INGREDIENT = 3;

    public static final int MEAL_BASE_ARGUMENTS_COUNT = 2;
    public static final int MIN_MEAL_ARGUMENTS = MEAL_BASE_ARGUMENTS_COUNT + ARGUMENTS_PER_INGREDIENT;

    public static final int RECIPE_BASE_ARGUMENTS_COUNT = 2;
    public static final int MIN_RECIPE_ARGUMENTS = RECIPE_BASE_ARGUMENTS_COUNT + ARGUMENTS_PER_INGREDIENT;

    public static final String SUCCESSFULLY_EXPORTED_DATA_MESSAGE = "Successfully exported session data to your files.";
    public static final String SUCCESSFULLY_IMPORTED_DATA_MESSAGE
            = "Successfully imported data from your files. Current session is overwritten.";
    public static final String SUCCESSFULLY_LOGGED_OUT_MESSAGE = "Successfully logged out. You are now in Guest mode.";
}
