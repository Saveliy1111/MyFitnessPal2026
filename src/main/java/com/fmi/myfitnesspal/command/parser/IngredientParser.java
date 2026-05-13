package com.fmi.myfitnesspal.command.parser;

import java.util.ArrayList;
import java.util.List;

import static com.fmi.myfitnesspal.constants.GlobalConstants.ARGUMENTS_PER_INGREDIENT;

public final class IngredientParser {

    private IngredientParser() {
    }

    public static List<ParsedIngredient> parse(List<String> arguments, int startingIndex) {
        List<ParsedIngredient> parsedIngredients = new ArrayList<>();

        for (int i = startingIndex; i < arguments.size(); i += ARGUMENTS_PER_INGREDIENT) {
            String foodBrand = arguments.get(i);
            String foodDescription = arguments.get(i + 1);
            double servingSize = Double.parseDouble(arguments.get(i + 2));

            parsedIngredients.add(new ParsedIngredient(foodBrand, foodDescription, servingSize));
        }

        return parsedIngredients;
    }
}
