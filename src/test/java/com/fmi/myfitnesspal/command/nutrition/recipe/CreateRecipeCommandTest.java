package com.fmi.myfitnesspal.command.nutrition.recipe;
import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.exception.InvalidCommandException;
import com.fmi.myfitnesspal.nutrition.food.Food;
import com.fmi.myfitnesspal.nutrition.food.FoodId;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.foodpool.InMemoryFoodPool;
import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.nutrition.recipepool.InMemoryRecipePool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public final class CreateRecipeCommandTest {

    private CreateRecipeCommand createRecipeCommand;
    private RecipePool recipePool;
    private FoodPool foodPool;

    @BeforeEach
    public void setUp() {
        recipePool = new InMemoryRecipePool();
        foodPool = new InMemoryFoodPool();
        createRecipeCommand = new CreateRecipeCommand(recipePool, foodPool);

        Food milk = Food.builder(new FoodId("Vereia", "Milk"), 1, 50).build();
        Food eggs = Food.builder(new FoodId("Homemade", "Eggs"), 1, 70).build();

        foodPool.addFood(milk);
        foodPool.addFood(eggs);
    }

    @Test
    public void testExecuteWithValidArguments() throws InvalidCommandException {
        List<String> arguments = new ArrayList<>();
        arguments.add("Pancakes");
        arguments.add("4.0");
        arguments.add("Vereia");
        arguments.add("Milk");
        arguments.add("2.0");
        arguments.add("Homemade");
        arguments.add("Eggs");
        arguments.add("3.0");

        String result = createRecipeCommand.execute(arguments);

        assertEquals(GlobalConstants.SUCCESSFULLY_CREATED_RECIPE_MESSAGE, result);

        Recipe createdRecipe = recipePool.getRecipe(new RecipeId("Pancakes"));
        assertNotNull(createdRecipe);
        assertEquals(4.0, createdRecipe.getTotalServings());
        assertEquals(2, createdRecipe.getIngredients().size());
    }
}
