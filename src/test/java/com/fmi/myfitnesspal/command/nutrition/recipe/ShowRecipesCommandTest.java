package com.fmi.myfitnesspal.command.nutrition.recipe;

import com.fmi.myfitnesspal.command.utility.CommandUtilities;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.EatingTime;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.InMemoryFoodDiary;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class ShowRecipesCommandTest {

    private ShowRecipesCommand showRecipesCommand;
    private FoodDiary diary;
    private LocalDate date;

    @BeforeEach
    public void setUp() {
        diary = new InMemoryFoodDiary();
        showRecipesCommand = new ShowRecipesCommand(diary);
        date = LocalDate.parse("12.03.2024", CommandUtilities.DATE_FORMATTER);
    }

    @Test
    public void testExecuteWithValidArguments() throws InvalidCommandException {
        Recipe recipe = new Recipe(new RecipeId("Pancakes"), 4.0);

        Food eggs = Food.builder(new FoodId("Homemade", "Eggs"), 1, 70).build();
        Food flour = Food.builder(new FoodId("Sofia", "Flour"), 1, 350).build();

        recipe.addIngredient(eggs, 2.0);
        recipe.addIngredient(flour, 0.5);

        diary.addNutritionElement(date, EatingTime.BREAKFAST, recipe, 4.0);

        List<String> arguments = new ArrayList<>();
        arguments.add("12.03.2024");
        arguments.add("Breakfast");

        String expectedResult = recipe.toString() + System.lineSeparator();

        assertEquals(expectedResult, showRecipesCommand.execute(arguments));
    }
}
