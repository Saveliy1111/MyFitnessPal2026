package com.fmi.myfitnesspal.user;

import com.fmi.myfitnesspal.user.activitylevel.ActivityLevel;
import com.fmi.myfitnesspal.user.country.Country;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.weight.Weight;

public final class User {
    private UserName userName;
    private Height height;
    private Weight weight;
    private int age;
    private Sex sex;
    private Country country;
    private ActivityLevel activityLevel;
    private Integer dailyCalorieGoal;

    public User(UserName userName, Height height, Weight weight, int age, Sex sex, Country country,
                ActivityLevel activityLevel, Integer dailyCalorieGoal) {
        this.userName = userName;
        this.height = height;
        this.weight = weight;
        this.age = age;
        this.sex = sex;
        this.country = country;
        this.activityLevel = activityLevel;
        this.dailyCalorieGoal = dailyCalorieGoal;
    }

    public UserName getUserName() {
        return userName;
    }

    public Height getHeight() {
        return height;
    }

    public Weight getWeight() {
        return weight;
    }

    public int getAge() {
        return age;
    }

    public Sex getSex() {
        return sex;
    }

    public Country getCountry() {
        return country;
    }

    public ActivityLevel getActivityLevel() {
        return activityLevel;
    }

    public Integer getDailyCalorieGoal() {
        return dailyCalorieGoal;
    }

    public void setWeight(Weight weight) {
        this.weight = weight;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setActivityLevel(ActivityLevel activityLevel) {
        this.activityLevel = activityLevel;
    }

    public void setDailyCalorieGoal(Integer dailyCalorieGoal) {
        this.dailyCalorieGoal = dailyCalorieGoal;
    }

}
