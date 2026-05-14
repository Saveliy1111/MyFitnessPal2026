package com.fmi.myfitnesspal.command.nutrition.recipe;

import com.fmi.myfitnesspal.command.utility.CommandUtilities;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.InMemoryFoodDiary;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.nutrition.recipepool.InMemoryRecipePool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public final class AddRecipeCommandTest {

    private AddRecipeCommand addRecipeCommand;
    private FoodDiary foodDiary;
    private RecipePool recipePool;
    private LocalDate date;

    @BeforeEach
    public void setUp() {
        foodDiary = new InMemoryFoodDiary();
        recipePool = new InMemoryRecipePool();
        addRecipeCommand = new AddRecipeCommand(foodDiary, recipePool);
        date = LocalDate.parse("12.03.2024", CommandUtilities.DATE_FORMATTER);

        Recipe recipe = new Recipe(new RecipeId("Pancakes"), 4.0);
        recipePool.addRecipe(recipe);
    }

    @Test
    public void testExecuteWithValidArguments() throws InvalidCommandException {
        List<String> arguments = new ArrayList<>();
        arguments.add("12.03.2024");
        arguments.add("Breakfast");
        arguments.add("Pancakes");
        arguments.add("1.5");

        String result = addRecipeCommand.execute(arguments);

        assertEquals(GlobalConstants.SUCCESSFULLY_ADDED_RECIPE_MESSAGE, result);
        assertFalse(foodDiary.getRecipesByDateAndEatingTime(date, EatingTime.BREAKFAST).isEmpty());
    }
}
