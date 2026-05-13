package com.fmi.myfitnesspal.command.nutrition.food;

import com.fmi.myfitnesspal.command.ExecutableCommand;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.food.Food;


import java.time.LocalDate;
import java.util.List;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.validateArgumentsCount;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseEatingTime;
import static com.fmi.myfitnesspal.command.utility.CommandUtilities.parseDate;

public final class ShowFoodsCommand implements ExecutableCommand {
    private static final String COMMAND_NAME = "show-foods";
    private static final int ARGUMENTS_COUNT = 2;
    private final FoodDiary diary;

    public ShowFoodsCommand(FoodDiary diary) {
        this.diary = diary;
    }

    @Override
    public String execute(List<String> arguments) throws InvalidCommandException {
        validateArgumentsCount(arguments, ARGUMENTS_COUNT);

        LocalDate date = parseDate(arguments.get(0));
        EatingTime eatingTime = parseEatingTime(arguments.get(1));

        List<Food> foods = this.diary.getFoodsByDateAndEatingTime(date, eatingTime);
        if (foods.isEmpty()) {
            return GlobalConstants.NO_FOODS_LOGGED_MESSAGE;
        }

        StringBuilder result = new StringBuilder();
        for (Food food : foods) {
            result.append(food.toString());
            result.append(System.lineSeparator());
        }

        return result.toString();
    }

    @Override
    public String name() {
        return COMMAND_NAME;
    }

    @Override
    public String getHelp() {
        return "Usage: " + COMMAND_NAME + " <date> <eatingTime>";
    }
}
