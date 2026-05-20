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
import com.fmi.myfitnesspal.command.nutrition.food.AddFoodCommand;
import com.fmi.myfitnesspal.command.nutrition.meal.AddMealCommand;
import com.fmi.myfitnesspal.command.nutrition.food.CreateFoodCommand;
import com.fmi.myfitnesspal.command.nutrition.meal.CreateMealCommand;
import com.fmi.myfitnesspal.command.nutrition.recipe.AddRecipeCommand;
import com.fmi.myfitnesspal.command.nutrition.recipe.CreateRecipeCommand;
import com.fmi.myfitnesspal.command.nutrition.recipe.RemoveRecipeCommand;
import com.fmi.myfitnesspal.command.nutrition.recipe.ShowRecipesCommand;
import com.fmi.myfitnesspal.command.nutrition.report.GetWeeklyCaloriesCommand;
import com.fmi.myfitnesspal.command.nutrition.food.RemoveFoodCommand;
import com.fmi.myfitnesspal.command.nutrition.meal.RemoveMealCommand;
import com.fmi.myfitnesspal.command.nutrition.food.ShowFoodsCommand;
import com.fmi.myfitnesspal.command.nutrition.meal.ShowMealsCommand;
import com.fmi.myfitnesspal.command.help.HelpCommand;
import com.fmi.myfitnesspal.command.parser.WeekDateParser;
import com.fmi.myfitnesspal.command.user.LogoutCommand;
import com.fmi.myfitnesspal.command.user.goal.CheckCalorieGoalCommand;
import com.fmi.myfitnesspal.command.user.CreateUserCommand;
import com.fmi.myfitnesspal.command.user.goal.SetCalorieGoalCommand;
import com.fmi.myfitnesspal.command.user.SwitchUserCommand;
import com.fmi.myfitnesspal.command.storage.sync.ExportDataCommand;
import com.fmi.myfitnesspal.command.storage.sync.ImportDataCommand;
import com.fmi.myfitnesspal.command.utility.caloriereport.CalorieReportFormatter;
import com.fmi.myfitnesspal.command.water.AddWaterCommand;
import com.fmi.myfitnesspal.command.water.AddWaterPortionCommand;
import com.fmi.myfitnesspal.command.water.GetWaterCommand;
import com.fmi.myfitnesspal.command.water.RemoveWaterCommand;
import com.fmi.myfitnesspal.command.water.RemoveWaterPortionCommand;
import com.fmi.myfitnesspal.exercise.ExerciseDiary;
import com.fmi.myfitnesspal.exercise.ExercisePool;
import com.fmi.myfitnesspal.nutrition.fooddiary.ProxyFoodDiary;
import com.fmi.myfitnesspal.nutrition.fooddiary.FoodDiary;
import com.fmi.myfitnesspal.nutrition.foodpool.ProxyFoodPool;
import com.fmi.myfitnesspal.nutrition.foodpool.FoodPool;
import com.fmi.myfitnesspal.nutrition.mealpool.ProxyMealPool;
import com.fmi.myfitnesspal.nutrition.mealpool.MealPool;
import com.fmi.myfitnesspal.nutrition.recipepool.ProxyRecipePool;
import com.fmi.myfitnesspal.nutrition.recipepool.RecipePool;
import com.fmi.myfitnesspal.storage.sync.DataSyncManager;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.observer.UserBoundResource;
import com.fmi.myfitnesspal.user.observer.UserSessionListener;
import com.fmi.myfitnesspal.user.userpool.UserPool;
import com.fmi.myfitnesspal.water.waterdiary.ProxyWaterDiary;
import com.fmi.myfitnesspal.water.waterdiary.WaterDiary;
import org.external.chart.XChartVisualizer;
import com.fmi.myfitnesspal.user.CurrentSessionUser;
import com.fmi.myfitnesspal.user.calorieintakecalculator.CalorieIntakeCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_CALORIES_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.DAILY_MACROS_PIE_CHART_COMMAND_NAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.GUEST_USERNAME;
import static com.fmi.myfitnesspal.constants.GlobalConstants.WEEKLY_CALORIES_PIE_CHART_COMMAND_NAME;


public final class MyFitnessPalApp {

    private final UserPool userPool;
    private final FoodPool foodPool;
    private final MealPool mealPool;
    private final RecipePool recipePool;
    private final ProxyWaterDiary waterDiary;
    private final FoodDiary foodDiary;
    private final ExercisePool exercisePool;
    private final ExerciseDiary exerciseDiary;

    private final Scanner scanner;

    private final CurrentSessionUser currentSessionUser;
    private final List<UserSessionListener> userSessionListeners = new ArrayList<>();
    private final Optional<DataSyncManager> dataSyncManager;


    private final boolean persistent;
    public MyFitnessPalApp(boolean persistent) {
        this.scanner = new Scanner(System.in);
        this.currentSessionUser = new CurrentSessionUser();
        this.exercisePool = new ExercisePool();
        this.exerciseDiary = new ExerciseDiary(this.exercisePool);
        this.persistent = persistent;

        AppResourceFactory factory = new AppResourceFactory(this.persistent);

        this.userPool = factory.createUserPool();

        UserName initialUser = new UserName(GUEST_USERNAME);
        UserBoundResource<WaterDiary> waterDiaryManager
                = new UserBoundResource<>(initialUser, factory::createWaterDiary);
        UserBoundResource<FoodDiary> foodDiaryManager
                = new UserBoundResource<>(initialUser, factory::createFoodDiary);
        UserBoundResource<FoodPool> foodPoolManager
                = new UserBoundResource<>(initialUser, factory::createFoodPool);
        UserBoundResource<MealPool> mealPoolManager
                = new UserBoundResource<>(initialUser, factory::createMealPool);
        UserBoundResource<RecipePool> recipePoolManager
                = new UserBoundResource<>(initialUser, factory::createRecipePool);

        userSessionListeners.add(waterDiaryManager);
        userSessionListeners.add(foodDiaryManager);
        userSessionListeners.add(foodPoolManager);
        userSessionListeners.add(mealPoolManager);
        userSessionListeners.add(recipePoolManager);

        this.waterDiary = new ProxyWaterDiary(waterDiaryManager);
        this.foodDiary = new ProxyFoodDiary(foodDiaryManager);
        this.foodPool = new ProxyFoodPool(foodPoolManager);
        this.mealPool = new ProxyMealPool(mealPoolManager);
        this.recipePool = new ProxyRecipePool(recipePoolManager);

        this.dataSyncManager = factory.createDataSyncManager(
                this.currentSessionUser,
                this.foodDiary, this.foodPool,
                this.mealPool, this.recipePool,
                this.waterDiary
        );
    }

    public void run() {
        ExecutableCommandRegistry registry = new ExecutableCommandRegistry();
        PieChartVisualizer pieChartVisualizer = new XChartVisualizer();
        BarChartVisualizer barChartVisualizer = new XChartVisualizer();
        CalorieIntakeCalculator baseCalorieCalculator = new CalorieIntakeCalculator();
        CalorieReportFormatter calorieReportFormatter = new CalorieReportFormatter();
        WeekDateParser weekDateParser = WeekDateParser.getInstance();

        fillRegistry(registry, pieChartVisualizer, barChartVisualizer,
                baseCalorieCalculator, calorieReportFormatter, weekDateParser);

        Menu menu = new Menu(registry, this.scanner);
        menu.start();
    }

    private void fillRegistry(ExecutableCommandRegistry registry,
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
        registry.addCommand(new CreateRecipeCommand(this.recipePool, this.foodPool));
        registry.addCommand(new AddRecipeCommand(this.foodDiary, this.recipePool));
        registry.addCommand(new ShowRecipesCommand(this.foodDiary));
        registry.addCommand(new RemoveRecipeCommand(this.foodDiary));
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
        registry.addCommand(new SetCalorieGoalCommand(this.currentSessionUser, calorieCalculator, userPool));
        registry.addCommand(new CheckCalorieGoalCommand(this.foodDiary, this.currentSessionUser,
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

        registry.addCommand(new CreateUserCommand(this.userPool));
        registry.addCommand(new SwitchUserCommand(this.userPool, this.userSessionListeners, this.currentSessionUser));

        this.dataSyncManager.ifPresent(dataSyncManager -> {
            registry.addCommand(new ImportDataCommand(dataSyncManager));
            registry.addCommand(new ExportDataCommand(dataSyncManager));
        });

        registry.addCommand(new LogoutCommand(this.currentSessionUser, this.userSessionListeners));
    }
}
