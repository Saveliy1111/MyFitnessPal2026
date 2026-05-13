package com.fmi.myfitnesspal.command.nutrition.meal;

import com.fmi.myfitnesspal.command.utility.CommandUtilities;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.meal.Meal;
import com.fmi.myfitnesspal.nutrition.meal.MealId;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.nutrition.fooddiary.InMemoryFoodDiary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class RemoveMealCommandTest {
    private RemoveMealCommand removeMealCommand;
    private FoodDiary foodDiary;
    private LocalDate date;

    @BeforeEach
    public void setUp() {
        foodDiary = new InMemoryFoodDiary();
        removeMealCommand = new RemoveMealCommand(foodDiary);
        date = LocalDate.parse("12.03.2024", CommandUtilities.DATE_FORMATTER);

        Meal meal = new Meal(new MealId("Healthy Meal", "Veggie"));
        foodDiary.addNutritionElement(date, EatingTime.BREAKFAST, meal, 1.0);
    }

    @Test
    public void testExecuteWithValidArguments() throws InvalidCommandException {

        List<String> arguments = new ArrayList<>();
        arguments.add("12.03.2024");
        arguments.add("Breakfast");
        arguments.add("Healthy Meal");
        arguments.add("Veggie");

        assertEquals(GlobalConstants.SUCCESSFULLY_REMOVED_MEAL_MESSAGE, removeMealCommand.execute(arguments));
        assertTrue(foodDiary.getFoodsByDateAndEatingTime(date, EatingTime.BREAKFAST).isEmpty());
    }
}
