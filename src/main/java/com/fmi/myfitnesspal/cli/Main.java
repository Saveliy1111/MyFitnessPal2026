package com.fmi.myfitnesspal.cli;
import com.fmi.myfitnesspal.chart.BarChartVisualizer;
import com.fmi.myfitnesspal.chart.PieChartVisualizer;
import com.fmi.myfitnesspal.chart.strategy.DailyCaloriesPieChartStrategy;
import com.fmi.myfitnesspal.chart.strategy.DailyMacronutrientsPieChartStrategy;
import com.fmi.myfitnesspal.chart.strategy.WeeklyMacronutrientsPieChartStrategy;
import com.fmi.myfitnesspal.command.ExecutableCommandRegistry;
import com.fmi.myfitnesspal.command.PieChartCommand;
import com.fmi.myfitnesspal.command.exercise.CreateCardioExerciseCommand;
import com.fmi.myfitnesspal.command.exercise.CreateStrengthExerciseCommand;
import com.fmi.myfitnesspal.command.exercise.CreateWorkoutCommand;
import com.fmi.myfitnesspal.command.exercise.GetWeeklyCardioCommand;
import com.fmi.myfitnesspal.command.exercise.LogExerciseCommand;
import com.fmi.myfitnesspal.command.exercise.RemoveExerciseCommand;
import com.fmi.myfitnesspal.command.exercise.ShowCardioExercisesCommand;
import com.fmi.myfitnesspal.command.exercise.ShowDailyExerciseCommand;
import com.fmi.myfitnesspal.command.exercise.ShowExercisesCommand;
import com.fmi.myfitnesspal.command.exercise.ShowStrengthExercisesCommand;
import com.fmi.myfitnesspal.command.exercise.ShowWorkoutsCommand;
import com.fmi.myfitnesspal.command.food.AddFoodCommand;
import com.fmi.myfitnesspal.command.food.AddMealCommand;
import com.fmi.myfitnesspal.command.food.CreateFoodCommand;
import com.fmi.myfitnesspal.command.food.CreateMealCommand;
import com.fmi.myfitnesspal.command.food.GetWeeklyCaloriesCommand;
import com.fmi.myfitnesspal.command.food.RemoveFoodCommand;
import com.fmi.myfitnesspal.command.food.RemoveMealCommand;
import com.fmi.myfitnesspal.command.food.ShowFoodsCommand;
import com.fmi.myfitnesspal.command.food.ShowMealsCommand;
import com.fmi.myfitnesspal.command.help.HelpCommand;
import com.fmi.myfitnesspal.command.user.CheckCalorieGoalCommand;
import com.fmi.myfitnesspal.command.user.RegisterNewUserCommand;
import com.fmi.myfitnesspal.command.user.SetCalorieGoalCommand;
import com.fmi.myfitnesspal.command.utility.caloriereport.CalorieReportFormatter;
import com.fmi.myfitnesspal.command.water.AddWaterCommand;
import com.fmi.myfitnesspal.command.water.AddWaterPortionCommand;
import com.fmi.myfitnesspal.command.water.GetWaterCommand;
import com.fmi.myfitnesspal.command.water.RemoveWaterCommand;
import com.fmi.myfitnesspal.command.water.RemoveWaterPortionCommand;
import com.fmi.myfitnesspal.exercise.ExerciseDiary;
import com.fmi.myfitnesspal.exercise.ExercisePool;
import com.fmi.myfitnesspal.food.FoodDiary;
import com.fmi.myfitnesspal.food.FoodPool;
import com.fmi.myfitnesspal.food.MealPool;
import com.fmi.myfitnesspal.registration_cli.UserRegistration;
import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.storage.dataholders.FoodJsonFormat;
import com.fmi.myfitnesspal.storage.dataholders.WaterJsonFormat;
import com.fmi.myfitnesspal.storage.strategy.FoodPoolMappingStrategy;
import com.fmi.myfitnesspal.storage.strategy.WaterDiaryMappingStrategy;
import com.fmi.myfitnesspal.user.UserHolder;
import com.fmi.myfitnesspal.user.calorieintakecalculator.CalorieIntakeCalculator;
import com.fmi.myfitnesspal.water.WaterDiary;
import org.external.chart.XChartVisualizer;
import org.external.storage.JacksonFileStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_CALORIES_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_MACROS_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME;


public final class Main {
    private Main() {
    }

    public static void main(String[] args) {

        boolean shouldStoreFoodInFile = true;
        boolean shouldStoreWaterInFile = true;
        Path foodFilePath = Path.of("food.json");
        Path waterFilePath = Path.of("water.json");

        UserHolder userHolder = new UserHolder();
        WaterDiary waterDiary = new WaterDiary();
        FoodDiary foodDiary = new FoodDiary();
        FoodPool foodPool = new FoodPool();
        MealPool mealPool = new MealPool();
        ExercisePool exercisePool = new ExercisePool();
        ExerciseDiary exerciseDiary = new ExerciseDiary(exercisePool);


        DataStorage<FoodPool> foodStorage = new JacksonFileStorage<>(
                FoodJsonFormat.class,
                new FoodPoolMappingStrategy()
        );
        DataStorage<WaterDiary> waterStorage = new JacksonFileStorage<>(
                WaterJsonFormat.class,
                new WaterDiaryMappingStrategy()
        );
        PieChartVisualizer pieChartVisualizer = new XChartVisualizer();
        BarChartVisualizer barChartVisualizer = new XChartVisualizer();


        loadData(shouldStoreFoodInFile, shouldStoreWaterInFile,
                foodStorage, foodPool, foodFilePath,
                waterStorage, waterDiary, waterFilePath);


        ExecutableCommandRegistry registry = new ExecutableCommandRegistry();
        Scanner scanner = new Scanner(System.in);
        UserRegistration userRegistration = new UserRegistration(scanner);
        CalorieIntakeCalculator baseCalorieCalculator = new CalorieIntakeCalculator();
        CalorieReportFormatter calorieReportFormatter = new CalorieReportFormatter();

        fillRegistry(registry, waterDiary, foodPool, foodDiary, mealPool, exercisePool, exerciseDiary, userHolder,
                scanner, userRegistration, pieChartVisualizer, barChartVisualizer, baseCalorieCalculator,
                calorieReportFormatter);


        Menu menu = new Menu(registry, scanner);
        menu.start();


        saveData(shouldStoreFoodInFile, shouldStoreWaterInFile,
                foodStorage, foodPool, foodFilePath,
                waterStorage, waterDiary, waterFilePath);
    }

    private static void loadData(boolean loadFood, boolean loadWater,
                                 DataStorage<FoodPool> foodStorage, FoodPool foodPool, Path foodPath,
                                 DataStorage<WaterDiary> waterStorage, WaterDiary waterDiary, Path waterPath) {
        try {
            if (loadFood) {
                foodStorage.load(foodPool, foodPath);
            }
            if (loadWater) {
                waterStorage.load(waterDiary, waterPath);
            }
        } catch (IOException e) {
            System.err.println("Възникна грешка при зареждането на файловете: " + e.getMessage());
        }
    }

    private static void saveData(boolean saveFood, boolean saveWater,
                                 DataStorage<FoodPool> foodStorage, FoodPool foodPool, Path foodPath,
                                 DataStorage<WaterDiary> waterStorage, WaterDiary waterDiary, Path waterPath) {
        try {
            if (saveFood) {
                foodStorage.save(foodPool, foodPath);
            }
            if (saveWater) {
                waterStorage.save(waterDiary, waterPath);
            }
        } catch (IOException e) {
            System.err.println("Възникна грешка при запазването на файловете: " + e.getMessage());
        }
    }
    private static void fillRegistry(ExecutableCommandRegistry registry, WaterDiary waterDiary,
                                     FoodPool foodPool, FoodDiary foodDiary, MealPool mealPool,
                                     ExercisePool exercisePool, ExerciseDiary exerciseDiary,
                                     UserHolder userHolder,
                                     Scanner scanner, UserRegistration userRegistration,
                                     PieChartVisualizer pieChartVisualizer, BarChartVisualizer barChartVisualizer,
                                     CalorieIntakeCalculator calorieCalculator,
                                     CalorieReportFormatter calorieReportFormatter) {
        registry.addCommand(new AddWaterCommand(waterDiary));
        registry.addCommand(new AddWaterPortionCommand(waterDiary));
        registry.addCommand(new GetWaterCommand(waterDiary));
        registry.addCommand(new RemoveWaterCommand(waterDiary));
        registry.addCommand(new RemoveWaterPortionCommand(waterDiary));
        registry.addCommand(new CreateFoodCommand(foodPool));
        registry.addCommand(new AddFoodCommand(foodDiary, foodPool));
        registry.addCommand(new ShowFoodsCommand(foodDiary));
        registry.addCommand(new RemoveFoodCommand(foodDiary));
        registry.addCommand(new CreateMealCommand(mealPool, foodPool));
        registry.addCommand(new AddMealCommand(foodDiary, mealPool));
        registry.addCommand(new ShowMealsCommand(foodDiary));
        registry.addCommand(new RemoveMealCommand(foodDiary));
        registry.addCommand(new HelpCommand(registry));
        registry.addCommand(new RegisterNewUserCommand(scanner, userHolder, userRegistration));
        registry.addCommand(new CreateCardioExerciseCommand(exercisePool));
        registry.addCommand(new CreateStrengthExerciseCommand(exercisePool));
        registry.addCommand(new CreateWorkoutCommand(exercisePool));
        registry.addCommand(new LogExerciseCommand(exerciseDiary));
        registry.addCommand(new RemoveExerciseCommand(exerciseDiary));
        registry.addCommand(new ShowExercisesCommand(exercisePool));
        registry.addCommand(new ShowCardioExercisesCommand(exercisePool));
        registry.addCommand(new ShowDailyExerciseCommand(exerciseDiary));
        registry.addCommand(new ShowStrengthExercisesCommand(exercisePool));
        registry.addCommand(new ShowWorkoutsCommand(exercisePool));
        registry.addCommand(new GetWeeklyCaloriesCommand(foodDiary));
        registry.addCommand(new GetWeeklyCardioCommand(exerciseDiary));
        registry.addCommand(new PieChartCommand(
                DAILY_CALORIES_PIE_CHART_COMMAND_NAME,
                pieChartVisualizer,
                new DailyCaloriesPieChartStrategy(foodDiary)));
        registry.addCommand(new PieChartCommand(
                DAILY_MACROS_PIE_CHART_COMMAND_NAME,
                pieChartVisualizer,
                new DailyMacronutrientsPieChartStrategy(foodDiary)));
        registry.addCommand(new PieChartCommand(
                WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME,
                pieChartVisualizer,
                new WeeklyMacronutrientsPieChartStrategy(foodDiary)));
        registry.addCommand(new SetCalorieGoalCommand(userHolder, calorieCalculator));
        registry.addCommand(new CheckCalorieGoalCommand(foodDiary, userHolder,
                barChartVisualizer, calorieReportFormatter));
    }
}
