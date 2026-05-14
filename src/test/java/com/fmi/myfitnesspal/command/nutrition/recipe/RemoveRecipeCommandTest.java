package com.fmi.myfitnesspal.command.nutrition.recipe;
import com.fmi.myfitnesspal.command.utility.CommandUtilities;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.InMemoryFoodDiary;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class RemoveRecipeCommandTest {

    private RemoveRecipeCommand removeRecipeCommand;
    private FoodDiary foodDiary;
    private LocalDate date;

    @BeforeEach
    public void setUp() {
        foodDiary = new InMemoryFoodDiary();
        removeRecipeCommand = new RemoveRecipeCommand(foodDiary);
        date = LocalDate.parse("12.03.2024", CommandUtilities.DATE_FORMATTER);

        Recipe recipe = new Recipe(new RecipeId("Pancakes"), 4.0);
        foodDiary.addNutritionElement(date, EatingTime.BREAKFAST, recipe, 1.0);
    }

    @Test
    public void testExecuteWithValidArguments() throws InvalidCommandException {
        List<String> arguments = new ArrayList<>();
        arguments.add("12.03.2024");
        arguments.add("Breakfast");
        arguments.add("Pancakes");

        String result = removeRecipeCommand.execute(arguments);

        assertEquals(GlobalConstants.SUCCESSFULLY_REMOVED_RECIPE_MESSAGE, result);
        assertTrue(foodDiary.getRecipesByDateAndEatingTime(date, EatingTime.BREAKFAST).isEmpty());
    }
}
