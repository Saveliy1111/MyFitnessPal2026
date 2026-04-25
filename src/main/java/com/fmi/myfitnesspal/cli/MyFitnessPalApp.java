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
import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.command.user.CheckCalorieGoalCommand;
import com.fmi.myfitnesspal.command.user.RegisterNewUserCommand;
import com.fmi.myfitnesspal.command.user.SetCalorieGoalCommand;
import com.fmi.myfitnesspal.command.user.SwitchUserCommand;
import com.fmi.myfitnesspal.command.utility.caloriereport.CalorieReportFormatter;
import com.fmi.myfitnesspal.command.water.AddWaterCommand;
import com.fmi.myfitnesspal.command.water.AddWaterPortionCommand;
import com.fmi.myfitnesspal.command.water.GetWaterCommand;
import com.fmi.myfitnesspal.command.water.RemoveWaterCommand;
import com.fmi.myfitnesspal.command.water.RemoveWaterPortionCommand;
import com.fmi.myfitnesspal.exercise.ExerciseDiary;
import com.fmi.myfitnesspal.exercise.ExercisePool;
import com.fmi.myfitnesspal.food.fooddiary.ActiveUserFoodDiary;
import com.fmi.myfitnesspal.food.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.food.fooddiary.InMemoryFoodDiary;
import com.fmi.myfitnesspal.food.fooddiary.PersistentFoodDiary;
import com.fmi.myfitnesspal.food.foodpool.ActiveUserFoodPool;
import com.fmi.myfitnesspal.food.foodpool.FoodPool;
import com.fmi.myfitnesspal.food.foodpool.InMemoryFoodPool;
import com.fmi.myfitnesspal.food.foodpool.PersistentFoodPool;
import com.fmi.myfitnesspal.food.mealpool.ActiveUserMealPool;
import com.fmi.myfitnesspal.food.mealpool.InMemoryMealPool;
import com.fmi.myfitnesspal.food.mealpool.MealPool;
import com.fmi.myfitnesspal.food.mealpool.PersistentMealPool;
import com.fmi.myfitnesspal.registration_cli.UserRegistration;
import com.fmi.myfitnesspal.user.observer.UserResourceContainerManager;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;
import com.fmi.myfitnesspal.water.waterdiary.InMemoryWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.PersistentWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.ActiveUserWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.external.chart.XChartVisualizer;
import org.external.storage.JacksonFileStorage;
import org.external.storage.dataholder.FoodDiaryJsonFormat;
import org.external.storage.dataholder.FoodPoolJsonFormat;
import org.external.storage.dataholder.MealPoolJsonFormat;
import org.external.storage.dataholder.WaterDiaryJsonFormat;
import org.external.storage.strategy.FoodDiaryMappingStrategy;
import org.external.storage.strategy.FoodPoolMappingStrategy;
import org.external.storage.strategy.MealPoolMappingStrategy;
import org.external.storage.strategy.WaterDiaryMappingStrategy;
import com.fmi.myfitnesspal.user.UserHolder;
import com.fmi.myfitnesspal.user.calorieintakecalculator.CalorieIntakeCalculator;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static com.fmi.myfitnesspal.constants.GlobalConstants.BASE_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_CALORIES_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_MACROS_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_DIARY_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.FOOD_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.MEAL_POOL_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.USERS_DIRECTORY;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WATER_DIARY_FILE_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME;


public final class MyFitnessPalApp {

    private final FoodPool foodPool;
    private final ActiveUserWaterDiary waterDiary;
    private final MealPool mealPool;
    private final FoodDiary foodDiary;
    private final ExercisePool exercisePool;
    private final ExerciseDiary exerciseDiary;
    private final UserHolder userHolder;
    private final Scanner scanner;

    private final boolean persistent;
    private final List<UserSessionListener> userSessionListeners = new ArrayList<>();

    public MyFitnessPalApp(boolean persistent) {
        this.scanner = new Scanner(System.in);
        this.userHolder = new UserHolder();
        this.exercisePool = new ExercisePool();
        this.exerciseDiary = new ExerciseDiary(this.exercisePool);
        this.persistent = persistent;


        String initialUser = "Guest";
        UserResourceContainerManager<WaterDiary> waterDiaryManager
                = new UserResourceContainerManager<>(initialUser, this::createWaterDiary);
        UserResourceContainerManager<FoodDiary> foodDiaryManager
                = new UserResourceContainerManager<>(initialUser, this::createFoodDiary);
        UserResourceContainerManager<FoodPool> foodPoolManager
                = new UserResourceContainerManager<>(initialUser, this::createFoodPool);
        UserResourceContainerManager<MealPool> mealPoolManager
                = new UserResourceContainerManager<>(initialUser, this::createMealPool);

        userSessionListeners.add(waterDiaryManager);
        userSessionListeners.add(foodDiaryManager);
        userSessionListeners.add(foodPoolManager);
        userSessionListeners.add(mealPoolManager);

        this.waterDiary = new ActiveUserWaterDiary(waterDiaryManager);
        this.foodDiary = new ActiveUserFoodDiary(foodDiaryManager);
        this.foodPool = new ActiveUserFoodPool(foodPoolManager);
        this.mealPool = new ActiveUserMealPool(mealPoolManager);

    }

    public void run() {
        ExecutableCommandRegistry registry = new ExecutableCommandRegistry();
        UserRegistration userRegistration = new UserRegistration(this.scanner);
        PieChartVisualizer pieChartVisualizer = new XChartVisualizer();
        BarChartVisualizer barChartVisualizer = new XChartVisualizer();
        CalorieIntakeCalculator baseCalorieCalculator = new CalorieIntakeCalculator();
        CalorieReportFormatter calorieReportFormatter = new CalorieReportFormatter();
        WeekDateParser weekDateParser = WeekDateParser.getInstance();

        fillRegistry(registry, userRegistration, pieChartVisualizer, barChartVisualizer,
                baseCalorieCalculator, calorieReportFormatter, weekDateParser);

        Menu menu = new Menu(registry, this.scanner);
        menu.start();
    }

    private void fillRegistry(ExecutableCommandRegistry registry, UserRegistration userRegistration,
                              PieChartVisualizer pieChartVisualizer, BarChartVisualizer barChartVisualizer,
                              CalorieIntakeCalculator calorieCalculator,
                              CalorieReportFormatter calorieReportFormatter, WeekDateParser weekDateParser) {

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
                barChartVisualizer, calorieReportFormatter, weekDateParser));
        registry.addCommand(new GetWeeklyCaloriesCommand(this.foodDiary, weekDateParser));
        registry.addCommand(new GetWeeklyCardioCommand(this.exerciseDiary, weekDateParser));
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
                new WeeklyMacronutrientsPieChartStrategy(this.foodDiary, weekDateParser)));

        registry.addCommand(new SwitchUserCommand(this.userSessionListeners));
    }

    public WaterDiary createWaterDiary(String username) {
        if (persistent) {
            return new PersistentWaterDiary(
                    new InMemoryWaterDiary(),
                    new JacksonFileStorage<>(WaterDiaryJsonFormat.class, new WaterDiaryMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username, WATER_DIARY_FILE_NAME)
            );
        }
        return new InMemoryWaterDiary();
    }

    public FoodDiary createFoodDiary(String username) {
        if (persistent) {
            return new PersistentFoodDiary(
                    new InMemoryFoodDiary(),
                    new JacksonFileStorage<>(FoodDiaryJsonFormat.class, new FoodDiaryMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username, FOOD_DIARY_FILE_NAME)
            );
        }
        return new InMemoryFoodDiary();
    }

    public FoodPool createFoodPool(String username) {
        if (persistent) {
            return new PersistentFoodPool(
                    new InMemoryFoodPool(),
                    new JacksonFileStorage<>(FoodPoolJsonFormat.class, new FoodPoolMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username, FOOD_POOL_FILE_NAME)
            );
        }
        return new InMemoryFoodPool();
    }

    public MealPool createMealPool(String username) {
        if (persistent) {
            return new PersistentMealPool(
                    new InMemoryMealPool(),
                    new JacksonFileStorage<>(MealPoolJsonFormat.class, new MealPoolMappingStrategy()),
                    Path.of(BASE_DIRECTORY, USERS_DIRECTORY, username, MEAL_POOL_FILE_NAME)
            );
        }
        return new InMemoryMealPool();
    }
}
