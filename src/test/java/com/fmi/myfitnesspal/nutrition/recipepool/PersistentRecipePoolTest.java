package com.fmi.myfitnesspal.nutrition.recipepool;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.storage.DataStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class PersistentRecipePoolTest {

    @Mock
    private RecipePool memoryRecipePoolMock;

    @Mock
    private DataStorage<RecipePool> recipeStorageMock;

    private Path testFilePath;
    private PersistentRecipePool persistentRecipePool;

    @BeforeEach
    void setUp() throws IOException {
        testFilePath = Path.of("dummy_recipes.json");
        persistentRecipePool = new PersistentRecipePool(memoryRecipePoolMock, recipeStorageMock, testFilePath);

        verify(recipeStorageMock, times(1)).load(memoryRecipePoolMock, testFilePath);
    }

    @Test
    void addRecipeShouldTriggerSave() throws IOException {
        Recipe recipeMock = mock(Recipe.class);

        persistentRecipePool.addRecipe(recipeMock);

        verify(memoryRecipePoolMock, times(1)).addRecipe(recipeMock);
        verify(recipeStorageMock, times(1)).save(memoryRecipePoolMock, testFilePath);
    }

    @Test
    void addRecipeWithIOExceptionShouldNotThrow() throws IOException {
        Recipe recipeMock = mock(Recipe.class);

        doThrow(new IOException("Simulated disk error"))
                .when(recipeStorageMock).save(memoryRecipePoolMock, testFilePath);

        assertDoesNotThrow(() -> persistentRecipePool.addRecipe(recipeMock));

        verify(memoryRecipePoolMock, times(1)).addRecipe(recipeMock);
    }

    @Test
    void getRecipeDelegatesToMemoryPool() {
        RecipeId recipeIdMock = mock(RecipeId.class);
        Recipe expectedRecipe = mock(Recipe.class);
        when(memoryRecipePoolMock.getRecipe(recipeIdMock)).thenReturn(expectedRecipe);

        Recipe actualRecipe = persistentRecipePool.getRecipe(recipeIdMock);

        assertEquals(expectedRecipe, actualRecipe);
        verify(memoryRecipePoolMock, times(1)).getRecipe(recipeIdMock);
    }

    @Test
    void getAllRecipesDelegatesToMemoryPool() {
        Collection<Recipe> expectedRecipes = List.of(mock(Recipe.class));
        when(memoryRecipePoolMock.getAllRecipes()).thenReturn(expectedRecipes);

        Collection<Recipe> actualRecipes = persistentRecipePool.getAllRecipes();

        assertEquals(expectedRecipes, actualRecipes);
        verify(memoryRecipePoolMock, times(1)).getAllRecipes();
    }
}
