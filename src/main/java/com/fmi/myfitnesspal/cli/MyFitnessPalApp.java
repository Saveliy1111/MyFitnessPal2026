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
import com.fmi.myfitnesspal.food.foodpool.FoodPool;
import com.fmi.myfitnesspal.food.foodpool.InMemoryFoodPool;
import com.fmi.myfitnesspal.food.foodpool.PersistentFoodPool;
import com.fmi.myfitnesspal.food.mealpool.InMemoryMealPool;
import com.fmi.myfitnesspal.food.mealpool.MealPool;
import com.fmi.myfitnesspal.food.mealpool.PersistentMealPool;
import com.fmi.myfitnesspal.registration_cli.UserRegistration;
import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.water.waterdiary.InMemoryWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.PersistentWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.external.chart.XChartVisualizer;
import org.external.storage.JacksonFileStorage;
import org.external.storage.dataholder.FoodJsonFormat;
import org.external.storage.dataholder.MealJsonFormat;
import org.external.storage.dataholder.WaterJsonFormat;
import org.external.storage.strategy.FoodPoolMappingStrategy;
import org.external.storage.strategy.MealPoolMappingStrategy;
import org.external.storage.strategy.WaterDiaryMappingStrategy;
import com.fmi.myfitnesspal.user.UserHolder;
import com.fmi.myfitnesspal.user.calorieintakecalculator.CalorieIntakeCalculator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_CALORIES_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_MACROS_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME;


public final class MyFitnessPalApp {

    private final FoodPool foodPool;
    private final WaterDiary waterDiary;
    private final MealPool mealPool;
    private final FoodDiary foodDiary;
    private final ExercisePool exercisePool;
    private final ExerciseDiary exerciseDiary;
    private final UserHolder userHolder;
    private final Scanner scanner;

    public MyFitnessPalApp(boolean persistent) {
        this.scanner = new Scanner(System.in);
        this.userHolder = new UserHolder();
        this.foodDiary = new FoodDiary();
        this.exercisePool = new ExercisePool();
        this.exerciseDiary = new ExerciseDiary(this.exercisePool);

        if (persistent) {
            this.foodPool = createPersistentFoodPool();
            this.waterDiary = createPersistentWaterDiary();
            this.mealPool = createPersistentMealPool();

            loadInitialData();
        } else {
            this.foodPool = new InMemoryFoodPool();
            this.waterDiary = new InMemoryWaterDiary();
            this.mealPool = new InMemoryMealPool();
        }
    }

    public void run() {
        ExecutableCommandRegistry registry = new ExecutableCommandRegistry();
        UserRegistration userRegistration = new UserRegistration(this.scanner);
        PieChartVisualizer pieChartVisualizer = new XChartVisualizer();
        BarChartVisualizer barChartVisualizer = new XChartVisualizer();
        CalorieIntakeCalculator baseCalorieCalculator = new CalorieIntakeCalculator();
        CalorieReportFormatter calorieReportFormatter = new CalorieReportFormatter();

        fillRegistry(registry, userRegistration, pieChartVisualizer, barChartVisualizer,
                baseCalorieCalculator, calorieReportFormatter);

        Menu menu = new Menu(registry, this.scanner);
        menu.start();
    }

    private void loadInitialData() {
        try {
            DataStorage<FoodPool> foodStorage
                    = new JacksonFileStorage<>(FoodJsonFormat.class, new FoodPoolMappingStrategy());

            DataStorage<WaterDiary> waterStorage
                    = new JacksonFileStorage<>(WaterJsonFormat.class, new WaterDiaryMappingStrategy());

            DataStorage<MealPool> mealStorage
                    = new JacksonFileStorage<>(MealJsonFormat.class, new MealPoolMappingStrategy());

            foodStorage.load(this.foodPool, Path.of("food.json"));
            waterStorage.load(this.waterDiary, Path.of("water.json"));
            mealStorage.load(this.mealPool, Path.of("meals.json"));
        } catch (IOException e) {
            System.err.println("Note: Could not load initial data. Reason: " + e.getMessage());
            System.err.println("Starting with empty pools.");
        }
    }

    private FoodPool createPersistentFoodPool() {
        DataStorage<FoodPool> storage
                = new JacksonFileStorage<>(FoodJsonFormat.class, new FoodPoolMappingStrategy());

        return new PersistentFoodPool(new InMemoryFoodPool(), storage, Path.of("food.json"));
    }

    private WaterDiary createPersistentWaterDiary() {
        DataStorage<WaterDiary> storage
                = new JacksonFileStorage<>(WaterJsonFormat.class, new WaterDiaryMappingStrategy());

        return new PersistentWaterDiary(new InMemoryWaterDiary(), storage, Path.of("water.json"));
    }

    private MealPool createPersistentMealPool() {
        DataStorage<MealPool> storage = new JacksonFileStorage<>(MealJsonFormat.class, new MealPoolMappingStrategy());
        return new PersistentMealPool(new InMemoryMealPool(), storage, Path.of("meals.json"));
    }

    private void fillRegistry(ExecutableCommandRegistry registry, UserRegistration userRegistration,
                              PieChartVisualizer pieChartVisualizer, BarChartVisualizer barChartVisualizer,
                              CalorieIntakeCalculator calorieCalculator,
                              CalorieReportFormatter calorieReportFormatter) {

        registry.addCommand(new AddWaterCommand(this.waterDiary));
        registry.addCommand(new AddWaterPortionCommand(this.waterDiary));
        registry.addCommand(new GetWaterCommand(this.waterDiary));
        registry.addCommand(new RemoveWaterCommand(this.waterDiary));
        registry.addCommand(new RemoveWaterPortionCommand(this.waterDiary));
        registry.addCommand(new CreateFoodCommand(this.foodPool));
        registry.addCommand(new AddFoodCommand(this.foodDiary, this.foodPool));
        registry.addCommand(new ShowFoodsCommand(this.foodDiary));
        registry.addCommand(new RemoveFoodCommand(this.foodDiary));
        registry.addCommand(new CreateMealCommand(this.mealPool, this.foodPool));
        registry.addCommand(new AddMealCommand(this.foodDiary, this.mealPool));
        registry.addCommand(new ShowMealsCommand(this.foodDiary));
        registry.addCommand(new RemoveMealCommand(this.foodDiary));
        registry.addCommand(new CreateCardioExerciseCommand(this.exercisePool));
        registry.addCommand(new CreateStrengthExerciseCommand(this.exercisePool));
        registry.addCommand(new CreateWorkoutCommand(this.exercisePool));
        registry.addCommand(new LogExerciseCommand(this.exerciseDiary));
        registry.addCommand(new RemoveExerciseCommand(this.exerciseDiary));
        registry.addCommand(new ShowExercisesCommand(this.exercisePool));
        registry.addCommand(new ShowCardioExercisesCommand(this.exercisePool));
        registry.addCommand(new ShowDailyExerciseCommand(this.exerciseDiary));
        registry.addCommand(new ShowStrengthExercisesCommand(this.exercisePool));
        registry.addCommand(new ShowWorkoutsCommand(this.exercisePool));
        registry.addCommand(new HelpCommand(registry));
        registry.addCommand(new RegisterNewUserCommand(this.scanner, this.userHolder, userRegistration));
        registry.addCommand(new SetCalorieGoalCommand(this.userHolder, calorieCalculator));
        registry.addCommand(new CheckCalorieGoalCommand(this.foodDiary, this.userHolder,
                barChartVisualizer, calorieReportFormatter));
        registry.addCommand(new GetWeeklyCaloriesCommand(this.foodDiary));
        registry.addCommand(new GetWeeklyCardioCommand(this.exerciseDiary));
        registry.addCommand(new PieChartCommand(
                DAILY_CALORIES_PIE_CHART_COMMAND_NAME,
                pieChartVisualizer,
                new DailyCaloriesPieChartStrategy(this.foodDiary)));
        registry.addCommand(new PieChartCommand(
                DAILY_MACROS_PIE_CHART_COMMAND_NAME,
                pieChartVisualizer,
                new DailyMacronutrientsPieChartStrategy(this.foodDiary)));
        registry.addCommand(new PieChartCommand(
                WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME,
                pieChartVisualizer,
                new WeeklyMacronutrientsPieChartStrategy(this.foodDiary)));
    }
}
