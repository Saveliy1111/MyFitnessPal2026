package com.fmi.myfitnesspal.nutrition.recipepool;

import com.fmi.myfitnesspal.nutrition.recipe.Recipe;
import com.fmi.myfitnesspal.nutrition.recipe.RecipeId;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class ProxyRecipePoolTest {

    @Mock
    private UserBoundResource<RecipePool> recipePoolManagerMock;

    @Mock
    private RecipePool activeRecipePoolMock;

    private ProxyRecipePool proxyRecipePool;

    @BeforeEach
    void setUp() {
        proxyRecipePool = new ProxyRecipePool(recipePoolManagerMock);
        when(recipePoolManagerMock.getActiveResource()).thenReturn(activeRecipePoolMock);
    }

    @Test
    void addRecipeDelegatesToActivePool() {
        Recipe recipeMock = mock(Recipe.class);

        proxyRecipePool.addRecipe(recipeMock);

        verify(activeRecipePoolMock, times(1)).addRecipe(recipeMock);
    }

    @Test
    void getRecipeDelegatesAndReturnsCorrectly() {
        RecipeId recipeIdMock = mock(RecipeId.class);
        Recipe expectedRecipe = mock(Recipe.class);
        when(activeRecipePoolMock.getRecipe(recipeIdMock)).thenReturn(expectedRecipe);

        Recipe actualRecipe = proxyRecipePool.getRecipe(recipeIdMock);

        assertEquals(expectedRecipe, actualRecipe);
        verify(activeRecipePoolMock, times(1)).getRecipe(recipeIdMock);
    }

    @Test
    void getAllRecipesDelegatesAndReturnsCorrectly() {
        Collection<Recipe> expectedRecipes = List.of(mock(Recipe.class));
        when(activeRecipePoolMock.getAllRecipes()).thenReturn(expectedRecipes);

        Collection<Recipe> actualRecipes = proxyRecipePool.getAllRecipes();

        assertEquals(expectedRecipes, actualRecipes);
        verify(activeRecipePoolMock, times(1)).getAllRecipes();
    }
}
